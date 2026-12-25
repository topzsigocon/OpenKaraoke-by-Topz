OpenKaraoke – English/Taglish Update 13
Settings and Library Localization Audit

This patch completes several remaining Taglish translations in Settings:
- Storage and background-video labels
- Lyrics position and alignment labels
- Medium/balanced settings and color label
- Karaoke orientation choices and Off states

LibraryScreen was audited and already uses uiText() for its user-facing messages,
so it is intentionally not modified.

Only these files are included:
app/src/main/java/com/topz/karaoke/ui/SettingsScreen.kt
app/src/main/java/com/topz/karaoke/ui/SettingsExtras.kt
app/src/main/java/com/topz/karaoke/ui/SettingsMore.kt

No playback, MIDI, SoundFont loading, video behavior, folder scanning, or backup/
restore logic is changed. Extract at repository root and allow overwrite.
Then run: gradle assembleDebug --stacktrace
