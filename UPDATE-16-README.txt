OpenKaraoke – Update 16: Settings Option Language Consistency

Apply at the repository root and overwrite the two Kotlin files.

Files:
- app/src/main/java/com/topz/karaoke/ui/SettingsMore.kt
- app/src/main/java/com/topz/karaoke/ui/SettingsExtras.kt

Changes:
- Localized the remaining visible “Medium” choices for lyrics outline, lyrics size, and floating bubble size.
- English remains “Medium”; Taglish displays “Katamtaman”.
- No settings values, persistence, playback, MIDI, SoundFont, video, library, or backup/restore logic is changed.

Build check: gradle assembleDebug --stacktrace
