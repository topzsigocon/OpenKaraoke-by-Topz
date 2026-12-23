# OpenKaraoke language update — first implementation step

- Added a persisted `app_language` preference in `SettingsStore`.
- New installations default to `ENGLISH`.
- Added an English / Taglish selector near the top of Settings.
- Added `KaraokeViewModel.appLanguage` and `chooseAppLanguage()` to expose and persist the choice.
- Kept the existing project structure and karaoke/video implementation intact.

## Scope note
This is the language-preference foundation only. The full English/Taglish translation of every screen, dialog, notification, and playback message is not yet complete. The selector is ready, but the next pass must migrate the remaining hard-coded Filipino strings to language-aware text before this can be considered a complete localization release.

## Validation
Source-level changes were inspected. An Android Gradle build was not run in this environment.
