## The brake button stops the kart, a release is plain zero; the radio comes back by itself after an adapter replug

- id: brake-stops-and-radio-back-after-replug-20261023
- type: decision
- status: active
- platform: kmp
- area: cockpit
- date: 2026-10-23
- verified: 2026-10-23

### Decision
Brake (`CockpitViewModel`): the brake button / Space cuts the throttle to zero at once, lights the brake light and overrides the throttle while held (a key held through it needs a new press). The brake is zero, not a negative throttle (a negative throttle brakes and then reverses). Releasing the throttle is zero at once; the app sends no ramp (rejected: see Reason). Radio after a replug (`RadioKartRadioAp`, B14): on a radiod reconnect the access point drops the station at once (`RadioAccessPoint.radioLost`); the re-bring-up then tries until the radio is up, pausing 2 s and waiting for the adapter repository to resolve an adapter after each failed try (no adapter, or a bring-up error); meanwhile `beacon()` keeps the request and serves it, with the same ApConfig, when the radio is back. `KartRadioAp.radioRestore` (NONE, WAITING_FOR_ADAPTER, BRINGING_UP) tells the session, which shows `Recovering("the radio adapter is unplugged, plug it back in")` or `Recovering("the radio is starting again, which takes up to a minute")` instead of Beaconing while it waits for the kart; its internal state is unchanged.

### Reason
On the kart (B5, 2026-10-23) the controller holds the motor back at a zero throttle, so a release slows the kart down instead of letting it roll. A 1.5 s software ramp on release was tried the same night and rejected by the author: it made the kart hard to drive ("se vuelve medio inmanejable"); the author wants zero at once and the kart's own behaviour, with no artificial effect. No coast command is known in the protocol. Unplugging the adapter stopped the kart at once, but the radio never came back (the re-bring-up gave up "until the next reconnect", which never comes while radiod stays connected). With that fixed, the radio came back in 53 s (6 s to see the adapter, 46 s chip init) while the screen said Beaconing, and the author pressed Pair 6 s before it was on the air, which replaced the game network.

### Verified
CockpitViewModelTest (release zero at once, the brake override and its new-press rule), RadioKartRadioApTest (no adapter: kart dropped, nothing sent, the request kept, back by itself with the same key, radioRestore WAITING_FOR_ADAPTER, BRINGING_UP, NONE; a failed bring-up tried again; a disconnect during the wait; stop ending it), KartSessionRepositoryTest (the shown Recovering reasons while restoring, the session's own state otherwise). On hardware 2026-10-23 23:28: the radio came back by itself on the same network (log `mklhc-20261023-232209.log`); the kart rejoining by itself after a replug is still to be seen.

### Files
- feature/cockpit/presentation/src/commonMain/kotlin/com/mklhc/feature/cockpit/presentation/CockpitViewModel.kt
- core/data/src/commonMain/kotlin/com/mklhc/core/data/radio/KartRadioAp.kt
- core/data/src/commonMain/kotlin/com/mklhc/core/data/radio/RadioKartRadioAp.kt
- core/data/src/commonMain/kotlin/com/mklhc/core/data/session/KartSessionRepository.kt
- core/wifi-ap/src/commonMain/kotlin/com/mklhc/core/wifi_ap/ap/RadioAccessPoint.kt
- docs/HARDWARE_SETUP.md
