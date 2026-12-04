## Always attribute the origin of borrowed code

- id: always-attribute-the-origin-of-borrowed-code-20261014-223447
- type: architecture_decision
- status: active
- platform: shared
- area: workflow
- date: 2026-10-14
- verified: 2026-10-14

### Decision
Every ported or adapted file carries a header "Ported from|Adapted from <project> <URL>, <path> @ <commit> (<SPDX>)"; single ported functions get a function comment; golden vectors cite their generator and source; THIRD_PARTY_NOTICES.md lists all origins; commit messages name origins; reference-only sources are cited with a "no code copied" note.
### Reason
Explicit requirement of the author; license compliance across AGPL-3.0, GPL-2.0, BSD-3 and MIT.
### Alternatives considered
- Notices file only: insufficient traceability for the author.

### Files
- .ia-docs/designs/2026-10-14-mklhc-app-design.md
