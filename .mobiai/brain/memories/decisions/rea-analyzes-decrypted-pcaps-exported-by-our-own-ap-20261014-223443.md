## REA analyzes decrypted pcaps exported by our own AP

- id: rea-analyzes-decrypted-pcaps-exported-by-our-own-ap-20261014-223443
- type: architecture_decision
- status: active
- platform: kmp
- area: integration
- date: 2026-10-14
- verified: 2026-10-14

### Decision
REA is used on decrypted .pcap captures that MKLHC-App exports from its own access point, via WSL2 Ubuntu with TShark 4.x, to close protocol unknowns (LSP video control, keyframe requests, time sync, event channel, telemetry type 3). Findings go to .ia-docs/protocol/ and to Brain.
### Reason
Clean interoperability work on the author's own hardware; most of the protocol is already documented by OpenKart, mk-live and a community protocol wiki.
### Alternatives considered
- Kart firmware analysis: needs a flash dump.
- REA only on demand: loses systematic gap closing.

### Files
- .ia-docs/designs/2026-10-14-mklhc-app-design.md
