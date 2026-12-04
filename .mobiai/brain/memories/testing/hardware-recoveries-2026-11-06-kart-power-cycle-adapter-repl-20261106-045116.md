## Hardware recoveries 2026-11-06: kart power cycle, adapter replug and out-of-range all return to Driving by themselves

- id: hardware-recoveries-2026-11-06-kart-power-cycle-adapter-repl-20261106-045116
- type: testing_pattern
- status: active
- platform: kmp
- area: session
- date: 2026-11-06
- verified: 2026-11-06

Run 2026-11-06 01:37-01:46 (desktop, identity A, see the workflow entry on the Gradle daemon). Kart switched off for 72 s: it deauthenticates on power-off ('station left', not the 20 s inactivity drop, which stays unexercised), and on power-on it rejoined and reached Driving by itself in 1 s. Adapter unplugged while driving: radiod's RX loop ended (exit code 3), radiod was relaunched, the screen showed the unplug message, the adapter was back 7 s later, the radio came up again on the same network 47 s after that and the kart rejoined by itself, Driving 58 s after the unplug with no Pair or Start (closes B14; it also covers the radiod crash and relaunch path of B9). Out of range three times: each drop came from the 5202 keepalive (4 probes unanswered) and the session was back in Driving 3-7 s after the signal returned; once an RCD invoke timed out during the handshake and the next attempt succeeded. The stale-connection SYN_SENT RST of B15 never ran (no 'unacceptable ACK while connecting'). The type 3 line 'first frame status decoded' appeared once per session as designed. Not covered: camera hypothesis (no dumps that run), HUD with real motion, kart info box, the 30-minute soak.
