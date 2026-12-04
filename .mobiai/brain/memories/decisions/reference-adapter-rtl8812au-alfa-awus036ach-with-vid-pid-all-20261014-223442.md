## Reference adapter RTL8812AU (ALFA AWUS036ACH) with VID:PID allow-list

- id: reference-adapter-rtl8812au-alfa-awus036ach-with-vid-pid-all-20261014-223442
- type: architecture_decision
- status: deprecated
- platform: kmp
- area: radio
- date: 2026-10-14
- verified: 2026-10-14

### Decision
The reference adapter is the ALFA AWUS036ACH (RTL8812AU); MT7612U (ALFA AWUS036ACM) is secondary. Supported adapters are identified only by a USB VID:PID allow-list.
### Reason
RTL8812AU is the most validated chip in devourer and PixelPilot. Product names hide chip revisions (look-alike 8812BU/8811CU are unsupported), so VID:PID is authoritative.
### Alternatives considered
- AIC8800D80: FullMAC, no raw frame access, unsupported by devourer.
- MT7922: PCIe card, cannot attach to a phone.

### Files
- .ia-docs/designs/2026-10-14-mklhc-app-design.md
