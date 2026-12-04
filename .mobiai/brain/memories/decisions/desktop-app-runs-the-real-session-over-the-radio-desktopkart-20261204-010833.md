## Desktop app runs the real session over the radio (DesktopKartRuntime), as of 2026-12

- id: desktop-app-runs-the-real-session-over-the-radio-desktopkart-20261204-010833
- type: architecture_decision
- status: active
- platform: kmp
- area: app
- date: 2026-12-04
- verified: 2026-12-04
- supersedes: desktop-app-runs-the-real-session-over-the-radio-desktopkart-20261021-033904

Replaces desktop-app-runs-the-real-session-over-the-radio-desktopkart-20261021-033904 (its MKLHC_RADIO default and VideoDatagramDump name are gone; checked against the code on 2026-12-03).

Decision: the desktop app runs the real session. DesktopKartRuntime (app/desktopMain, package com.mklhc.app.desktop) owns a one-task-at-a-time scope (Dispatchers.Default.limitedParallelism(1)), the radiod socket in a short temp directory with a random token, DesktopRadioLink + RadiodSupervisor, RadioAccessPoint, RadioKartRadioAp (adapterState READY while radiod is connected and the adapter resolution is Use; radioConnection = link.connected), the USB adapter repository, a DataStorePairingStore in the data directory and KartSessionRepository. ConfinedKartSession moves the suspend commands and cancelPairing onto that scope (flows, setDriveCommand and setCaptureEnabled pass through). Main binds it through initKoin(extra = ...); MKLHC_DEMO=1 or --demo keeps the scripted demo on desktop. Android still binds the demo until its radio bring-up lands.

Configuration (environment): MKLHC_RADIO is retired (a set value only logs a start-up warning; the adapter is detected and chosen on the Kart link screen, see usb-adapter-detected-and-chosen-on-link-screen-20261023). MKLHC_RADIOD (default: the radiod build candidates from the repository root). MKLHC_DATA_DIR (default %APPDATA%\MKLHC, ~/Library/Application Support/MKLHC, $XDG_CONFIG_HOME/MKLHC or ~/.config/MKLHC; pairing file pairing.preferences_pb, owner-only on POSIX; run logs in logs/, ten kept). MKLHC_VIDEO_DUMP and MKLHC_TELEMETRY_DUMP: folders for DatagramDump, one file per stream and run (video-<time>.viddump with magic MKLHCVD1, telemetry-<time>.teldump with magic MKLHCTD1), records of u64 LE epoch micros + u32 LE length + the UDP payload as received, fed by KartSessionRepository's videoDatagramTap and telemetryDatagramTap; 256 MiB cap (stops with a warning), a failed write stops it with an error, the session never notices; both extensions git-ignored. Invalid values exit with code 2 naming the variable; a second instance on the same data directory is refused (exclusive lock on instance.lock, exit code 3).

Lifecycle rules: one guarded stop (window close, JVM shutdown hook, end of main, Cmd+Q via the close-all-windows quit strategy): session stop (at most 6 s; parks or powers off the kart per the shutdown-on-exit setting, on by default, then STOP_BEACON + SHUTDOWN), then the runtime shutdown (at most 6 s: close the link, wait up to 3 s for radiod to exit, stop the supervisor before its restart backoff, cancel the scopes, delete the socket directory, close the dumps). radiod powers the radio down and exits on socket EOF or reset as on SHUTDOWN, between commands only, not when killed. RadioKartRadioAp brings the radio up again with the same network after a radiod relaunch or an adapter replug. KartSessionRepository serialises start/startPairing/cancelPairing/stop with one Mutex (commandLock).

Hardware status: pairing, keyboard driving with the brake, live video, the HUD and the recoveries (kart power cycle, adapter replug, out of range) confirmed on hardware between 2026-10-21 and 2026-11-06. Still untested: Cmd+Q, the shutdown hook in a real run and the POSIX permission paths (Windows host only). Hardware runs start after gradlew --stop, see a-hardware-run-reuses-the-gradle-daemon-the-agent-started-an-20261106-045116.

### Files
- app/src/desktopMain/kotlin/com/mklhc/app/desktop/DesktopKartRuntime.kt
- app/src/desktopMain/kotlin/com/mklhc/app/desktop/DesktopRadioSettings.kt
- app/src/desktopMain/kotlin/com/mklhc/app/desktop/DatagramDump.kt
- app/src/desktopMain/kotlin/com/mklhc/app/Main.kt
- core/data/src/commonMain/kotlin/com/mklhc/core/data/radio/RadioKartRadioAp.kt
- core/data/src/commonMain/kotlin/com/mklhc/core/data/session/KartSessionRepository.kt
