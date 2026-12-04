## Presentation and libraries: Compose MP, MVVM, Koin, Kermit, DataStore

- id: presentation-and-libraries-compose-mp-mvvm-koin-kermit-datas-20261014-223445
- type: architecture_decision
- status: active
- platform: kmp
- area: architecture
- date: 2026-10-14
- verified: 2026-10-14

### Decision
Compose Multiplatform UI; MVVM with a single StateFlow and onAction per screen; Koin for DI; Kermit for logging using TAG = class name and "function(): message -> key=value"; DataStore for persistence; type-safe Compose Navigation; feature-layered modules with build-logic convention plugins and a version catalog.
### Reason
Matches the author's conventions; the cockpit is continuous state, simpler in MVVM. Kermit is multiplatform.
### Alternatives considered
- MVI: more ceremony for continuous state.
- Timber: Android-only, would need a facade for desktop (the author chose Kermit).

### Files
- .ia-docs/designs/2026-10-14-mklhc-app-design.md
