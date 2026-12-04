## DHCP replies must be broadcast while the client has no address (udhcpd rule)

- id: dhcp-replies-must-be-broadcast-while-the-client-has-no-addre-20261020-195342
- type: bug_fix
- status: active
- platform: kmp
- area: radio
- date: 2026-10-20
- verified: 2026-12-04

### Problem
On hardware (2026-10-20) the kart associated and sent its DHCP DISCOVER with the broadcast flag clear (flags 0x0000). Following RFC 2131 section 4.1 the server unicast the OFFER to the offered address (169.254.98.66). The kart never sent a REQUEST: it repeated the DISCOVER about ten times, sometimes sent a DECLINE with zero addresses, then deauthenticated and started over. The OFFER was well formed (IP and UDP checksums correct, options 53/54/51/1) and reached the kart as a unicast 802.11 frame.

### Fix (applied and verified)
Do what BusyBox udhcpd does (OpenKart runs it for the kart): send every reply to 255.255.255.255 while the client has no address yet (the reply's ciaddr is 0.0.0.0), whatever the broadcast flag, plus every NAK; unicast to the leased address only for a renewal (ciaddr set). At the 802.11 level the frame stays unicast to the station, since there is no group key. Applied in SpikeRunner.sendDhcpReply and NetstackNode.dispatchDhcp, documented in DhcpServer, and NetstackNodeTest now pins a flag-less DISCOVER and REQUEST getting a broadcast OFFER and ACK. On hardware the kart then sent its REQUEST at once and took the lease.

### Files
- core/netstack/src/commonMain/kotlin/com/mklhc/core/netstack/NetstackNode.kt
- core/netstack/src/commonMain/kotlin/com/mklhc/core/netstack/DhcpServer.kt
- core/netstack/src/commonTest/kotlin/com/mklhc/core/netstack/NetstackNodeTest.kt
- app/src/desktopMain/kotlin/com/mklhc/app/spike/SpikeSession.kt
