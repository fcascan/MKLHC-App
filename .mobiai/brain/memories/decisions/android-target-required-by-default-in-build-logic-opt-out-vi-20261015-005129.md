## Android target required by default in build-logic (opt out via -Pmklhc.android.enabled=false)

- id: android-target-required-by-default-in-build-logic-opt-out-vi-20261015-005129
- type: architecture_decision
- status: active
- platform: kmp
- area: build
- date: 2026-10-15
- verified: 2026-10-15

### Decision
In build-logic, the Android target of KMP modules is ENABLED by default. isAndroidTargetEnabled() returns true unless -Pmklhc.android.enabled=false is passed (which logs a one-time warning and configures desktop-only). :app applies com.android.application unconditionally.
### Reason
An earlier version auto-skipped the Android target when no SDK was detected, which meant a green `check` did not guarantee Android compiled (a reproducibility trap flagged in the Phase 0 code-quality review). Fail-fast on a missing SDK is safer: "green" now means Android compiled.
### Alternatives considered
- Default-skip-when-no-SDK: silently narrowed the build per machine/CI; rejected.

### Files
- build-logic/src/main/kotlin/com/mklhc/buildlogic/BuildLogicExtensions.kt
