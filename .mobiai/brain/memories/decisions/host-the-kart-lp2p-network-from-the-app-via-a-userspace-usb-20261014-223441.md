## Host the kart LP2P network from the app via a userspace USB driver

- id: host-the-kart-lp2p-network-from-the-app-via-a-userspace-usb-20261014-223441
- type: architecture_decision
- status: active
- platform: kmp
- area: radio
- date: 2026-10-14
- verified: 2026-10-14

### Decision
The app hosts the Fuji kart's LP2P access point itself on a stock, non-rooted phone using a commercial USB Wi-Fi adapter driven by the userspace driver devourer (OpenIPC). No extra computer, no root, no flashing.
### Reason
The kart only joins an LP2P network (hidden SSID, vendor IEs OUI 00:22:AA, static CCMP key, no WPA handshake) that phone hotspots and Wi-Fi Direct cannot create. devourer already demonstrates userspace AP mode with hardware beacon and hardware auto-ACK, and PixelPilot shows it runs on Android without root via the UsbManager file descriptor.
### Alternatives considered
- ESP32-S3 dongle with custom firmware: requires flashing hardware.
- Pocket Linux dongle (SBC in USB gadget mode + AR9271 + patched hostapd): extra SBC, power-hungry on OTG.
- External Linux base station running OpenKart: not attached to the phone.
- Rooted Android with kernel driver: root and per-phone kernel modules.

### Files
- .ia-docs/designs/2026-10-14-mklhc-app-design.md
