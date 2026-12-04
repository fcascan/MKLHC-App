## Targets: Android plus Desktop JVM with protocol logic in commonMain

- id: targets-android-plus-desktop-jvm-with-protocol-logic-in-comm-20261014-223441
- type: architecture_decision
- status: active
- platform: kmp
- area: architecture
- date: 2026-10-14
- verified: 2026-10-14

### Decision
Ship Android (product) and Desktop JVM (Windows/Linux, dev rig and power users). All 802.11, LP2P, CCMP, netstack and kart-protocol logic lives in commonMain; platform code only for USB, radiod launch, video decoding and entry points.
### Reason
Desktop iterates faster (no APK install, Wireshark alongside) and uses the same adapter through devourer + libusb. iOS cannot run userspace USB drivers.
### Alternatives considered
- Android only: loses the desktop rig.
- Android + iOS via an external base station: two link implementations, much more scope.

### Files
- .ia-docs/designs/2026-10-14-mklhc-app-design.md
