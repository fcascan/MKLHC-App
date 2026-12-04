## Raw telemetry dump (MKLHC_TELEMETRY_DUMP) for decoding type 3

- id: raw-telemetry-dump-mklhc-telemetry-dump-for-decoding-type-3-20261106-031817
- type: testing_pattern
- status: active
- platform: kmp
- area: kart-protocol
- date: 2026-11-06
- verified: 2026-11-06

Capture: set MKLHC_TELEMETRY_DUMP to a folder (may be the video dump's folder) and run the desktop app; every datagram reaching the telemetry port (5116), type octet included and before decoding, goes to telemetry-<date>-<time>.teldump. The video dump became DatagramDump with a Stream enum (VIDEO keeps magic MKLHCVD1 and .viddump unchanged; TELEMETRY uses MKLHCTD1 and .teldump), same record layout: u64 LE receive time in microseconds, u32 LE length, payload; short last record dropped by a reader. KartSessionRepository has telemetryDatagramTap mirroring videoDatagramTap (a failing tap is logged once per loop at error and never stops the telemetry). Measured from the 2026-10-24 01:49 run log: type 3 payload is always 87 octets after the type octet, about 30 per second while streaming (14,767 in 593 s including out-of-range gaps). TelemetryDecoder no longer logs each type 3 datagram (that line was 14,767 debug lines in that run); the session logs 'telemetryLoop(): type 3 telemetry is arriving, not decoded' once per telemetry loop. Offline helper (git-ignored): .ia-docs/telemetry-analysis/teldump_summary.py (rates per type, per-octet table, candidate LE u16/s16/u32/f32 fields, CSV export); capture sequence in .ia-docs/plans/2026-11-06-b8-telemetry-capture.md. Status: unit tests and gate green; no dump captured on hardware yet, so the type 3 layout is still unknown. Dumps stay local (*.teldump git-ignored).

### Files
- app/src/desktopMain/kotlin/com/mklhc/app/desktop/DatagramDump.kt
- app/src/desktopMain/kotlin/com/mklhc/app/desktop/DesktopKartRuntime.kt
- core/data/src/commonMain/kotlin/com/mklhc/core/data/session/KartSessionRepository.kt
- core/kart-protocol/src/commonMain/kotlin/com/mklhc/core/kart_protocol/telemetry/TelemetryDecoder.kt
