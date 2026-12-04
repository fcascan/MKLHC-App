## A fatal orchestrator error left the network beaconing with nothing serving it

- id: a-fatal-orchestrator-error-left-the-network-beaconing-with-n-20261024-051931
- type: bug_fix
- status: active
- platform: kmp
- area: session
- date: 2026-10-24
- verified: 2026-10-24

Problem: when KartSessionRepository.orchestrate() ended in LinkState.Failed (seen 2026-10-21 when the kart refused its pairing service until the connect window ran out), the network stack was stopped but the radio kept beaconing the pairing network until the user pressed cancel, so the kart kept rejoining a dead network with its DHCP requests unanswered (the Open item of bugfix 'Pairing from the desktop app failed: the kart refused the first connect to its pairing service'). Fix 2026-10-24: the fatal catch stops the node and then the radio under NonCancellable (takeRadioOffTheAirAfterFatalError(), the same order as cancelPairing) before publishing Failed; a failure to stop is logged at error and the link still settles on Failed. A later start()/startPairing() brings the radio up again (relaunchOrchestrator -> radioAp.start()). The commandLock guarantees the old orchestrator's stop finishes before a new start. Test: KartSessionRepositoryTest.aFatalPairingErrorTakesThePairingNetworkOffTheAir (radio stopped and no beacon by the time Failed is seen, then Start beacons GAME again). Status: unit-tested, gate green; not seen on hardware (a fatal pairing error is rare).

### Files
- core/data/src/commonMain/kotlin/com/mklhc/core/data/session/KartSessionRepository.kt
- core/data/src/commonTest/kotlin/com/mklhc/core/data/session/KartSessionRepositoryTest.kt
