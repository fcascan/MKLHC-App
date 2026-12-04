## devourer isolated in a GPL-2.0-only radiod helper process; app stays AGPL-3.0

- id: devourer-isolated-in-a-gpl-2-0-only-radiod-helper-process-ap-20261014-223443
- type: architecture_decision
- status: active
- platform: kmp
- area: radiod
- date: 2026-10-14
- verified: 2026-10-14

### Decision
The app remains AGPL-3.0. devourer (GPL-2.0-only) is linked only into radiod, a separate C++ helper process with its own GPL-2.0 LICENSE, which exchanges raw 802.11 frames and simple commands with the app over a local socket. Android passes the USB fd via LocalSocket.setFileDescriptorsForSend; desktop radiod opens the adapter by VID:PID.
### Reason
GPL-2.0-only is incompatible with AGPL-3.0 and, per the FSF, with the Apache-2.0 libraries every Kotlin/Android app bundles. An arm's-length socket interface between separate programs keeps both licenses clean and adds crash isolation.
### Alternatives considered
- GPL-2.0-only app linking devourer in-process: conflicts with bundled Apache-2.0 libraries.
- Clean-room userspace driver under AGPL: estimated 3-5 months.

### Files
- .ia-docs/designs/2026-10-14-mklhc-app-design.md
- LICENSE
