## Hardware run 2026-10-21: full pairing from the desktop app, game session with video and telemetry

- id: hardware-run-2026-10-21-full-pairing-from-the-desktop-app-ga-20261204-010833
- type: testing_pattern
- status: active
- platform: kmp
- area: session
- date: 2026-12-04
- verified: 2026-12-04
- supersedes: hardware-run-full-pairing-from-the-desktop-app-20261021

Replaces hardware-run-full-pairing-from-the-desktop-app-20261021 (same record; its notes on the video decoder, the reassembler and type 3 described that day and were fixed later, which the old text did not say).

Result (hardware, 2026-10-21, TP-Link Archer T3U on WinUSB, channel 6, run with the MKLHC_RADIO variable of that time): GO for the complete pairing from the desktop app. First attempt: handshake complete, then the kart refused the connect to its pairing service 5106 (RST) and the app failed fatally without sending SetGroupInfo (see bugfix pairing-from-the-desktop-app-failed-the-kart-refused-the-first-connect-20261021). Second attempt, with the connect retry: Pair a kart, the kart scanned the QR in the window, SetGroupInfo went through, the kart reset onto the game network and the game session came up: about 86,700 decrypted frames in roughly 5 minutes, mostly 1452-octet video datagrams (UDP payload 1416) plus telemetry. Being decrypted with the game key, which the kart only gets through SetGroupInfo, proves the pairing was stored. Closing the window ran the exit path: requesting kart power-off, every connection reset, beacon stopped, radiod down, data directory released; three WLAN scans confirmed the BSSID off air.

Observed that day, resolved since:
- Telemetry type 3 (87 octets) arrived undecoded; it is decoded since 2026-11-06 as Telemetry.FrameStatus (see telemetry-type-3-is-decoded-as-telemetry-framestatus-camera-20261106-042921).
- The video reassembler trimmed surplus at the end of nearly every frame and dropped stray continuations: every continuation starts with a 13-octet header it kept (see video-datagram-layout-measured-from-a-raw-dump-20261021); fixed the same day. The desktop cockpit then had no H.264 decoder; it decodes with FFmpeg since 2026-10-21 (see desktop-video-is-decoded-with-ffmpeg-javacpp-lgpl-20261021).
- The per-frame decrypt debug line flooded the Terminal panel and hid the pairing lines; the line is gone and every run is written to a log file since 2026-10-23.
- Driving was not tried that day; it was confirmed on 2026-10-23.

### Files
- core/data/src/commonMain/kotlin/com/mklhc/core/data/session/KartSessionRepository.kt
- core/kart-protocol/src/commonMain/kotlin/com/mklhc/core/kart_protocol/video/LspVideoReassembler.kt
- core/video/src/desktopMain/kotlin/com/mklhc/core/video/VideoSurface.desktop.kt
