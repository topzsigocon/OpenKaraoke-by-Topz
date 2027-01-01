OpenKaraoke Update 08 - Finish English / Taglish UI localization

Apply this ZIP at the ROOT of the OpenKaraoke repository and allow the three Kotlin files to overwrite.

Files updated:
- app/src/main/java/com/topz/karaoke/ui/LibraryScreen.kt
- app/src/main/java/com/topz/karaoke/ui/SettingsExtras.kt
- app/src/main/java/com/topz/karaoke/ui/SettingsScreen.kt

What changed:
1. Completes English / Taglish text for the Library empty state and Add to Queue action.
2. Localizes remaining Floating Bubble, highlight color, size, opacity, and position labels.
3. Localizes remaining Settings language description, folder controls, and Karaoke layout/position/alignment choices.
4. Keeps English as the default and Taglish as the optional language.

Preserved:
- TXT backup and restore from Update 07. This patch does not overwrite BackupManager.kt, KaraokeViewModel.kt, or SettingsMore.kt.
- Existing ZIP backup / restore.
- Audio playback, MIDI handling, SoundFont loading, background video import and enable/disable, folder selection, and scanning logic.

Build:
  gradle assembleDebug --stacktrace

After building, switch between English and Taglish and check Library and Settings screens. Also confirm the TXT backup controls from Update 07 are still present.
