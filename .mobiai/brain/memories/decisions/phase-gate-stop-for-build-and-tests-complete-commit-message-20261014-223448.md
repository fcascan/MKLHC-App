## Phase gate: stop for build and tests, complete commit message, author commits

- id: phase-gate-stop-for-build-and-tests-complete-commit-message-20261014-223448
- type: architecture_decision
- status: active
- platform: shared
- area: workflow
- date: 2026-10-14
- verified: 2026-10-14

### Decision
After every phase or stage: stop; hand over the change list, Android and Desktop build commands, the full test command (all earlier tests green), the hardware evidence plan if any, and a complete commit message (Conventional Commits subject + body with code origins) without Co-Authored-By or any AI/tool mention. The author builds, tests, commits and pushes before the next phase starts. MobiAI git automation only on request.
### Reason
The author verifies every step and keeps a human-authored history.
### Alternatives considered
- MobiAI create-pr automation per phase: the author prefers manual commits.

### Files
- .ia-docs/designs/2026-10-14-mklhc-app-design.md
