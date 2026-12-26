OpenKaraoke Update 15 - Settings Taglish Label Consistency

Overlay these files at the repository root and allow overwrite:
- app/src/main/java/com/topz/karaoke/ui/SettingsScreen.kt
- app/src/main/java/com/topz/karaoke/ui/SettingsExtras.kt

Changes are limited to Taglish display labels:
- Storage -> Imbakan
- Background video -> Video sa background
- Lyrics position -> Posisyon ng lyrics
- Lyrics alignment -> Alignment ng lyrics
- Balanced -> Balanse

English labels remain unchanged. No settings values, audio behavior, MIDI,
SoundFont, video playback, folder scanning, queue, or backup/restore logic
has been modified.

Build: gradle assembleDebug --stacktrace
