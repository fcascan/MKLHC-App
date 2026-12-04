## Toolchain version pins (KMP), as of 2026-12

- id: toolchain-version-pins-kmp-as-of-2026-12-20261204-010833
- type: architecture_decision
- status: active
- platform: kmp
- area: build
- date: 2026-12-04
- verified: 2026-12-04
- supersedes: phase-0-toolchain-version-pins-kmp-late-2026-20261014-231119

Replaces phase-0-toolchain-version-pins-kmp-late-2026-20261014-231119 (its compileSdk 35 was wrong and the libraries it left open are pinned now; checked against gradle/libs.versions.toml on 2026-12-03).

Pins: Gradle 8.14.3 (wrapper), Kotlin 2.2.20, AGP 8.13.0, Compose Multiplatform 1.9.3, foojay-resolver-convention 1.0.0, kotlinx-coroutines 1.10.2, Kermit 2.2.0, Koin 4.1.1 (koin-compose 4.1.1), DataStore 1.1.7, ZXing core 3.5.4, FFmpeg through the JavaCPP presets 8.1.2-1.5.14 with JavaCPP 1.5.14 (desktop H.264, LGPL build only), androidx activity-compose 1.11.0, JetBrains lifecycle-viewmodel-compose 2.9.4, JetBrains navigation-compose 2.9.2, JUnit BOM 5.14.4, Turbine 1.2.1, AssertK 0.28.1, JVM target 21. Android: minSdk 26, compileSdk 36, targetSdk 35. Android native builds (radiod for the phone) use the SDK's NDK 29.0.13599879 and CMake 4.1.2.

Reason (unchanged): deliberately not bleeding-edge; Kotlin 2.2.x + AGP 8.13 + Compose MP 1.9.x is a mutually compatible, released KMP set, avoiding the Kotlin 2.3 / AGP 9 churn. Bump only deliberately, one coordinated change at a time.

### Files
- gradle/libs.versions.toml
- gradle/wrapper/gradle-wrapper.properties
