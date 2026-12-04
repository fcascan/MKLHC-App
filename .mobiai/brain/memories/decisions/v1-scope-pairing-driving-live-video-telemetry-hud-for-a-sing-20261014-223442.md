## v1 scope: pairing, driving, live video, telemetry HUD for a single kart

- id: v1-scope-pairing-driving-live-video-telemetry-hud-for-a-sing-20261014-223442
- type: architecture_decision
- status: active
- platform: kmp
- area: architecture
- date: 2026-10-14
- verified: 2026-10-14

### Decision
v1 = QR pairing, driving (throttle, steering, brake light, 30 Hz, deadman), live camera video, telemetry HUD (battery, signal, IMU horizon, G-meter). Single kart. v2 roadmap = video recording, physical gamepad/keyboard, sounds (horn, engine, reverse beeper), kart motion and on-screen animations, AR detection of track elements.
### Reason
Smallest product that delivers the core remote-driving experience; the author explicitly deferred the rest.
### Alternatives considered
- Recording and gamepad in v1: deferred by the author.
- Multi-kart support: not needed by the author.

### Files
- .ia-docs/designs/2026-10-14-mklhc-app-design.md
