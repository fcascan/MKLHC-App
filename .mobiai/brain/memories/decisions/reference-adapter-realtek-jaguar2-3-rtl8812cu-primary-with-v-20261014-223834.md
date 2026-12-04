## Reference adapter: Realtek Jaguar2/3 (RTL8812CU primary) with VID:PID allow-list

- id: reference-adapter-realtek-jaguar2-3-rtl8812cu-primary-with-v-20261014-223834
- type: architecture_decision
- status: active
- platform: kmp
- area: radio
- date: 2026-10-14
- verified: 2026-10-14

### Decision
Reference adapters are Realtek Jaguar2/3: primary RTL8812CU (LB-LINK WDN1300H, 0bda:c812); widely sold alternative RTL8822BU (TP-Link Archer T3U, 2357:012d); low-power option RTL8811CU (COMFAST CF-811AC, 0bda:c811). RTL8812AU (0bda:8812) is allowed but not recommended. Supported adapters are identified only by a USB VID:PID allow-list.
### Reason
devourer's AP harnesses are bench-validated on Jaguar2/3 adapters (harness default 0bda:c812). On Jaguar1 (RTL8812AU) devourer marks every injected TX descriptor as broadcast, so unicast frames to the kart get no hardware ACK-wait and no retries; Jaguar2/3 set it from addr1's group bit, so unicast frames are retried by hardware. Supersedes the earlier RTL8812AU-primary entry.
### Alternatives considered
- RTL8812AU primary (ALFA AWUS036ACH): no unicast retries on Jaguar1.
- MT7612U: opt-in build flag and external firmware files.
- AIC8800D80: FullMAC, unsupported. MT7922: PCIe.

### Files
- .ia-docs/designs/2026-10-14-mklhc-app-design.md
