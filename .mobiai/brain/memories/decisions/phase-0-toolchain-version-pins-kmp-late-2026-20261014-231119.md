## Phase 0 toolchain version pins (KMP, late-2026)

- id: phase-0-toolchain-version-pins-kmp-late-2026-20261014-231119
- type: architecture_decision
- status: deprecated
- platform: kmp
- area: build
- date: 2026-10-14
- verified: 2026-10-14

### Decision
Phase 0 toolchain pins, confirmed available on Maven Central / Google Maven / Gradle services on 2026-10-14: Gradle 8.14.3, Kotlin 2.2.20, AGP 8.13.0, Compose Multiplatform 1.9.3, coroutines 1.10.2, Kermit 2.2.0, ZXing core 3.5.4, JUnit BOM 5.14.4, AssertK 0.28.1, androidx activity-compose 1.11.0, JetBrains lifecycle-viewmodel-compose 2.9.4, foojay-resolver-convention 1.0.0, JDK 21, Android minSdk 26 / compileSdk 35.
### Reason
Deliberately not bleeding-edge: Kotlin 2.2.x + AGP 8.13 + Compose MP 1.9.x is a mutually compatible, released KMP set (avoids Kotlin 2.3/AGP 9 churn). Koin, DataStore, Turbine, navigation-compose versions to be confirmed at first use.
### Alternatives considered
- Kotlin 2.3.x / AGP 9.x: newest but less settled for a from-scratch KMP build.

### Files
- gradle/libs.versions.toml
- .ia-docs/plans/2026-10-14-mklhc-app-implementation-plan.md
