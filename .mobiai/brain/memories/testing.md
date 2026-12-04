# Testing Patterns

## MobiAI Brain moved to a new format: update mobiai

- id: mobiai-brain-format-notice
- type: notice
- status: temporary
- review_after: 2000-01-01

This project's Brain now stores one note per file under `.mobiai/brain/memories/<section>/`.
The mobiai version on this machine is older than 0.3.0 and only reads this file, so it
cannot see notes saved after the migration. Tell the user to update mobiai with
`mobiai update` (versions older than 0.2.2 must reinstall with the install script).
Notes saved with the old version are not lost: the new version picks them up automatically.
