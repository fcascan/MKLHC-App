## Userspace Kotlin IP stack instead of VpnService/TUN

- id: userspace-kotlin-ip-stack-instead-of-vpnservice-tun-20261014-223444
- type: architecture_decision
- status: active
- platform: kmp
- area: netstack
- date: 2026-10-14
- verified: 2026-10-14

### Decision
core:netstack implements ARP, a single-lease DHCP server, IPv4, UDP and a minimal single-peer TCP in pure Kotlin, on top of the software AP. The API is shaped so an OS-backed implementation (Android VpnService) can replace it if needed.
### Reason
Identical code on Android and Desktop, no VPN consent dialog or VPN-slot conflict, no admin rights or TUN/Wintun drivers on desktop, compatible with Google Play policy, fully unit-testable.
### Alternatives considered
- Android VpnService + Linux TUN + Windows Wintun: real kernel TCP but three platform plumbings, consent dialog, Play VPN policy, admin on desktop. Kept as fallback.

### Files
- .ia-docs/designs/2026-10-14-mklhc-app-design.md
