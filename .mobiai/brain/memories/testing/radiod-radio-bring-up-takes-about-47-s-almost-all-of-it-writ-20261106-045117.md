## radiod radio bring-up takes about 47 s, almost all of it writing the baseband and RF tables

- id: radiod-radio-bring-up-takes-about-47-s-almost-all-of-it-writ-20261106-045117
- type: testing_pattern
- status: active
- platform: kmp
- area: radiod
- date: 2026-11-06
- verified: 2026-11-06

Measured 2026-11-06 on the TP-Link Archer T3U (RTL8822BU, cut 3) on WinUSB, in two bring-ups of the same run (first Start and after an adapter replug), both about 47 s: USB open, power-on and firmware download take under 0.3 s; 'applying BB phy_reg (2984 words) + agc_tab (21368 words)' takes 31 s and 'applying RF radioa (10638 words) + radiob (9234 words)' 12.6 s, so about 1.3 ms per table entry, consistent with one synchronous USB control transfer per register write (plus any delay entries in the RF tables). This is the wait the user sees on every Start and after every replug ('the radio is starting again, which takes up to a minute'). Not investigated yet: whether the tables are filtered by their condition entries (rfe_type, band) before writing, whether consecutive writes can be batched, and how long the same tables take on Linux or Android.
