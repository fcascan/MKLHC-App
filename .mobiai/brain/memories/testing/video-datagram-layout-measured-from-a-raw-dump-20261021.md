## Video datagram layout measured from a raw dump: every datagram has a 13-octet header

- id: video-datagram-layout-measured-from-a-raw-dump-20261021
- type: testing_pattern
- status: active
- platform: kmp
- area: video
- date: 2026-10-21
- verified: 2026-10-21

### Capture
`MKLHC_VIDEO_DUMP=spike-captures\video` (commit b4ad353), game session on the paired kart, 72.8 s: 20,345 datagrams, all 1416 octets (the kart pads the last one of a frame with stale buffer content), 2,185 frames (2,112 with FRAM at octet 13, 73 keyframes with the L2 block and FRAM at 43), no loss. The analysis scripts were throwaway Python over the dump format.

### Layout (confirmed on every datagram)
- Octets 0-1 `ec c1`; 2-4 a big-endian datagram sequence number, +1 per datagram; 5 a group number, +1 per group; 6 the datagrams in the group (up to 14), 7 the index in it (0-based); 10 repeats octet 4. A keyframe spans several groups, so a group is not a video frame.
- Octets 8-12 of a plain datagram are a 5-octet chunk header ending in a 2-octet field at 11-12: `80 1f` before a FRAM record (0x1f = 31, the length octet the reassembler already uses for rawStart), `85 72` on a full continuation, `ba 00`/`ba 01`/`b6 00`/`be 00` on the last datagram of a group. A keyframe start has the L2 block at 8 and the same 5-octet pattern right before FRAM at 43.
- H.264 in a continuation starts at octet 13. With octet 11 = 0x85 it is `(octets 11-12 & 0x7FF) + 1` octets (1395 normally; 1391-1394 in 10 datagrams); the last datagram of a frame carries the rest from octet 13, cut by the FRAM length (superseded by B3 below: from octet 17, after a 4-octet field the FRAM size counts). The 8-octet trailer and the padding are not H.264.
- Check: under that model 2,171 of 2,185 frames end exactly in their last datagram, and the octet there is always an rbsp stop byte (80, c0, 40, 60, e0, 20, a0) followed by 00 00, the end of a slice. The other 14 are off by 0 or 1 octet and are exactly the frames holding an odd-length (0x56e-0x571) continuation (resolved by B3 below).

### What it means for LspVideoReassembler
It appended continuations from octet 0, so every continuation added 13 header octets to the frame: the frame filled early (the surplus seen in the logs), came out corrupt, and a trailing continuation was sometimes dropped as having no frame in progress.

### Fix (applied 2026-10-21, backlog B1, then corrected by B3 below; not yet re-run on hardware)
`LspVideoReassembler` now starts every continuation at octet 13; a chunk of type 0x80 (octet 11 & 0xF8, the kart's `85 72`) holds `(field & 0x7FF) + 1` octets and the stale octets after it are ignored; other chunks (`ba 00`...) run to the trailer and the FRAM length trims the padding. A non-successor sequence number (24-bit, wrapping) with a frame in progress drops that frame with a warning; datagrams under 21 octets are dropped; `reset()` forgets the sequence. Constants in `LspVideo` (DATAGRAM_HEADER, SEQUENCE_*, CHUNK_*). Replaying the real dump through the Kotlin code (throwaway test): 2,185 of 2,185 frames emitted, none dropped, all starting with `00 00 00 01` and ending on an rbsp stop byte; 14 trailing datagrams dropped: the frames holding an odd-length chunk complete one datagram early, so their last datagram has no frame to join and their final octet may be wrong (B2). Test vectors in `LspTestVectors` build the measured layout; never commit real dump bytes.

### B2: the 14 frames that close one datagram early (investigated 2026-10-21, no code change)
They are the kart's quirk at the end of an access unit, around the NEXT access unit's start code:
- In 12 of them the frame's last 0x80 chunk ends with an Annex-B start (`00 00 01 09`, or `00 00 00 01`), which can never be inside a slice; 10 of those chunks have a short length (0x56e-0x571), 2 the normal 0x572. The frame's last 3 octets then come at the start of the group's last datagram (`01 7d 40`, `65 4a 20`, `28 2e 80`..., each ending on an rbsp stop byte), followed by pieces of the next AUD (`00 30 00`, `01 09 30`).
- Leaving a trailing `00 00 01 09` out of a chunk and taking the rest from the last datagram closes 10 more frames exactly (2,181 of 2,185); the other 4 still disagree by one octet with the FRAM length (they end on `00`, or on a `01` after the stop byte), so no single rule matches all of them, and the FRAM length may count one octet of the next start code.
- Today those 14 frames come out at their FRAM length ending in a dangling `00 00 01` (or with the stop byte missing) and the last datagram is dropped as an orphan: at worst the last macroblocks of 0.6% of pictures, resynchronised by the next frame.
- Decision: no heuristic until a real decoder can say which bytes are right (B3/B4). Scripts: `.ia-docs/video-analysis/viddump_odd.py`, `viddump_aud_tail.py`, `viddump_rest.py`.
- Resolved by B3 (below): the 4-octet frame-end field explains it (the "3 octets" above were that field, not H.264). With the frame length at FRAM size - 38 these frames close exactly before the stray `00 00 01 09`, and the frame's last datagram arrives as an orphan.

### B3: FFmpeg as the judge (2026-10-21)
FFmpeg 8.1.2 (`org.bytedeco:ffmpeg:8.1.2-1.5.14`, LGPL build, through a throwaway desktop test) decoded the frames rebuilt from the capture. With the B1 model about 700 frames had errors in their bottom macroblock rows (44-49 of 50), so the end of each frame was wrong. Decoding variants settled it: the frame's last datagram (chunk type not 0x80: `ba`/`b6`/`be 00`; a keyframe spanning two groups ends its first group on a sized chunk) carries a 4-octet field at octets 13-16 (it steps by about 4168 per frame) and its H.264 starts at 17; the FRAM size counts that field, so the H.264 length is FRAM size - 34 - 4. Every frame of the capture ends with exactly one such datagram. Under that model the Kotlin `LspVideoReassembler` output was byte-identical to the validated export and FFmpeg decoded 2,184 frames (1280x800, about 2.6 ms each on this laptop) with 0 errors and 0 corrupt frames; the only messages were for the very first frame, which arrives before the first keyframe's SPS/PPS. Implemented as `LspVideo.FRAME_END_FIELD`, subtracted inside `findFramStart` so `expectedH264Len` is the true H.264 length (FRAM_SIZE_OVERHEAD stays 34 for the FRAM record). Stream format: H.264 High profile (100), level 3.2, CABAC, 8x8 transform on, 1 reference frame, 30 fps, IDR every 30 frames, about 3.2 Mbit/s (`viddump_sps.py`).

### Live re-run with the fixed reassembler (2026-10-21, commit aea2196)
Game session on the paired kart (Start, not Pair), `MKLHC_VIDEO_DUMP=spike-captures\video`, 90 s: 25,151 datagrams, 2,700 frames (90 keyframes), same stream format. In the surviving log, no datagram dropped and no frame abandoned by the reassembler (before B1: orphan continuations and surplus on every frame); the "surplus trimmed" lines left are the last datagram's padding, one per frame. The dump fits the model: 2,699 frames with exactly one frame-end datagram, every frame ending on a non-zero octet; one datagram was lost over the radio (one sequence step of 2), which merged two frames, the case the sequence check drops. Clean stop again (kart power-off, beacon off by three WLAN scans). Not decoded live yet: that is B4.
