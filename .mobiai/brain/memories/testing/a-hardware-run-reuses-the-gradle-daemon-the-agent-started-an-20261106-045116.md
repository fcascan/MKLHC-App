## A hardware run reuses the Gradle daemon the agent started and inherits the Claude app's virtualized APPDATA

- id: a-hardware-run-reuses-the-gradle-daemon-the-agent-started-an-20261106-045116
- type: testing_pattern
- status: active
- platform: kmp
- area: workflow
- date: 2026-11-06
- verified: 2026-11-06

Found 2026-11-06: the author's ':app:run' from a normal PowerShell at 01:34 and 01:37 ran in Gradle daemon pid 963188, which the agent had started at 00:05 from the Claude desktop app (MSIX) for its test runs (daemon log: the same daemon served both). The app JVM forked by that daemon inherits the package's file virtualization, so it read and wrote the virtualized %LOCALAPPDATA%\Packages\Claude_pzs8sxrjxfjjc\LocalCache\Roaming\MKLHC\pairing.preferences_pb (identity A, BSSID 32:8d:c9:b5:ef:3b; the file changed at 01:02:54, during that run's pairing), while the log files still went to the real %APPDATA%\MKLHC\logs. Effects: the kart, paired with identity B (16:0b:b4:ec:82:0c), never joined on Start, so every run of the day needed Pair (which moved the kart to A), and the environment variables for the dumps did not reach the app. Rule: before any hardware run that follows agent builds, run '.\gradlew.bat --stop' from the normal PowerShell (or Android Studio's terminal) and then ':app:run', so a fresh daemon starts outside the package. Check in the log: the BSSID in 'serve(): beacon started' must be identity B's. Still to confirm on the next run that --stop gives identity B back (the kart will then need one Pair to move back to B).
