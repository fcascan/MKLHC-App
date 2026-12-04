## The desktop app logs every run to a file, and the teleop loop logs each change of the command it sends

- id: desktop-log-file-and-teleop-change-log-20261023
- type: decision
- status: active
- platform: kmp
- area: logging
- date: 2026-10-23
- verified: 2026-10-23

### Decision
The desktop app (radio mode) adds a `DesktopLogFile` Kermit writer once the data directory is locked: one file per run, `<data dir>/logs/mklhc-yyyyMMdd-HHmmss.log` (`-2`, `-3` on a clash), the ten newest kept (only regular files named exactly like a log file are pruned, ordered by start time then attempt). `log()` only formats and queues (bounded, 10,000 lines; a full queue drops lines and the file says how many); one daemon thread writes and flushes whenever the queue empties; the first failed write stops the file with one error line; `close()` runs last in the exit stop, bounded by 2 s in all, and `EXIT_STOP_WAIT_MS` includes it. The per-frame `onDataFrame(): data frame decrypted` debug line is gone. `KartSessionRepository.teleopLoop` logs one line per change of the command on the wire, `teleopLoop(): drive command changed -> throttle= steering= brakeLight= cause=input|deadman|notDriving` (cuts at info, input at debug); the repository's logger is a constructor parameter.

### Reason
B5 (drive on hardware) is checked from the log: every safety case must leave a line, and a run must survive the Terminal panel's 1,000-line buffer, which the per-frame line (about 300/s with video) used to overflow (B7).

### Verified
DesktopLogFileTest (naming, format, stack trace, pruning incl. the -2/-10 order and look-alikes, close, a writer that falls behind, a failing write, a stuck disk at close) and KartSessionRepositoryTest (exact teleop lines and the deadman cut at info). On hardware 2026-10-23: two runs kept whole (15,582 and 18,749 lines), every B5 step found in them.

### Files
- app/src/desktopMain/kotlin/com/mklhc/app/desktop/DesktopLogFile.kt
- app/src/desktopMain/kotlin/com/mklhc/app/Main.kt
- core/data/src/commonMain/kotlin/com/mklhc/core/data/session/KartSessionRepository.kt
- core/wifi-ap/src/commonMain/kotlin/com/mklhc/core/wifi_ap/ap/RadioAccessPoint.kt
- docs/HARDWARE_SETUP.md
