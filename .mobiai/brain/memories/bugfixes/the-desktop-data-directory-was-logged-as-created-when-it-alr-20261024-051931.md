## The desktop data directory was logged as created when it already existed

- id: the-desktop-data-directory-was-logged-as-created-when-it-alr-20261024-051931
- type: bug_fix
- status: active
- platform: kmp
- area: app
- date: 2026-10-24
- verified: 2026-10-24

Problem (hardware run 2026-10-21 11:56): createOwnerOnlyDirectory() logged 'data directory created' although %APPDATA%\MKLHC and its pairing file had existed for hours (the identity was intact). Files.isDirectory answered false for the existing directory, probably while the antivirus held it, and Files.createDirectories then did nothing but the log still claimed a creation, which would hide a real loss of the pairing identity. Fix 2026-10-24: the directory itself is created with Files.createDirectory (parents with createDirectories), so 'created' is logged only after a real creation; a FileAlreadyExistsException goes to acceptExistingDirectoryOrRethrow(), which logs at warn 'the data directory was already there although the first check missed it, nothing created' and rethrows when a file, not a directory, is at the path. Same handling on the POSIX branch, plus the usual permission warning. The first check is injectable (firstLook) so tests can play the false negative. Tests: DesktopDataDirectoryTest aMissingDataDirectoryIsLoggedAsCreated, anExistingDataDirectoryTheFirstCheckMissesIsNotLoggedAsCreated, aFileWhereTheDataDirectoryGoesIsStillAnError. Status: gate green on Windows; the POSIX branch runs only on Linux/macOS (no host here).

### Files
- app/src/desktopMain/kotlin/com/mklhc/app/desktop/DesktopDataDirectory.kt
- app/src/desktopTest/kotlin/com/mklhc/app/desktop/DesktopDataDirectoryTest.kt
