## Desktop app runs the real session over the radio (DesktopKartRuntime)

- id: desktop-app-runs-the-real-session-over-the-radio-desktopkart-20261021-033904
- type: architecture_decision
- status: deprecated
- platform: kmp
- area: app
- date: 2026-10-21
- verified: 2026-10-21

### Decision
The desktop app runs the real session: `DesktopKartRuntime` (app/desktopMain, package com.mklhc.app.desktop) owns a one-task-at-a-time scope (`Dispatchers.Default.limitedParallelism(1)`), the radiod socket in a short temp directory with a random token, `DesktopRadioLink` + `RadiodSupervisor`, `RadioAccessPoint`, `RadioKartRadioAp` (adapterState READY while radiod is connected, `radioConnection = link.connected`), a `DataStorePairingStore` in the data directory and `KartSessionRepository`; `ConfinedKartSession` moves the suspend commands and `cancelPairing` onto that scope (flows, setDriveCommand and setCaptureEnabled pass through). Main binds it through `initKoin(extra = ...)` (Koin 4.1.1 lets the later module override the demo); Android still binds the scripted demo. `MKLHC_DEMO=1` / `--demo` keeps the demo on desktop.

### Configuration (environment)
`MKLHC_RADIO` (vvvv:pppp, default 0bda:c812; the Archer T3U is 2357:012d), `MKLHC_RADIOD` (default: the radiod build candidates from the repository root, where `:app:run` now runs), `MKLHC_DATA_DIR` (default %APPDATA%\MKLHC, ~/Library/Application Support/MKLHC, $XDG_CONFIG_HOME/MKLHC or ~/.config/MKLHC; pairing file `pairing.preferences_pb`, created owner-only on POSIX), `MKLHC_DEMO`, `MKLHC_VIDEO_DUMP` (a folder; when set, `VideoDatagramDump` writes every video UDP payload as received, before `LspVideoReassembler`, to `video-<yyyyMMdd-HHmmss>.viddump`: magic `MKLHCVD1`, then records of u64 LE epoch micros + u32 LE length + payload; one unbuffered write per record, 256 MiB cap, a failure or the cap stops it with one warning, never touching the session; `*.viddump` is git-ignored because it holds the camera picture; fed through `KartSessionRepository`'s `videoDatagramTap`). Invalid values exit with code 2 naming the variable; a second instance on the same data directory is refused (exclusive lock on `instance.lock`, exit code 3).

### Lifecycle rules
- Exit: one guarded stop (window close, JVM shutdown hook, end of main, Cmd+Q via the close-all-windows quit strategy): session stop (at most 6 s; parks or powers off the kart per the shutdown-on-exit setting, which is on by default, then STOP_BEACON + SHUTDOWN) and then the runtime shutdown (at most 6 s: close the link, wait up to 3 s for radiod to exit, stop the supervisor before its restart backoff, cancel the scopes, delete the socket directory).
- radiod powers the radio down and exits on socket EOF or reset as it does on SHUTDOWN (radiod/src/main.cpp runSession/runRadiod), but only between commands and not when it is killed.
- `RadioKartRadioAp` redoes bringUp and re-serves the same ApConfig after a radiod relaunch while started; `start()` retries its bring-up once on the radiod that replaces one that dropped during it (a crash in INIT, or a start right after a stop).
- `KartSessionRepository` serialises start/startPairing/cancelPairing/stop with one Mutex (`commandLock`), because relaunchOrchestrator suspends before publishing the new job and a command in that gap left an orchestrator running.

### Not verified yet
Cmd+Q, the shutdown hook in a real run and the POSIX permission tests are untested on this Windows host. A completed pairing sends SetGroupInfo, which replaces the kart's stored pairing. The hardware run of 2026-10-21 paired a kart from the desktop app and ran the game session with video and telemetry, and the window close stopped everything cleanly (see testing "Hardware run: full pairing from the desktop app"); driving and the raw video dump are not tried on hardware yet.

### Files
- app/src/desktopMain/kotlin/com/mklhc/app/desktop/DesktopKartRuntime.kt
- app/src/desktopMain/kotlin/com/mklhc/app/desktop/DesktopRadioSettings.kt
- app/src/desktopMain/kotlin/com/mklhc/app/Main.kt
- core/data/src/commonMain/kotlin/com/mklhc/core/data/radio/RadioKartRadioAp.kt
- core/data/src/commonMain/kotlin/com/mklhc/core/data/session/KartSessionRepository.kt
