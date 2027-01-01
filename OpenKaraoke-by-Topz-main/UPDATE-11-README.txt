OpenKaraoke - Update 11: Lyrics Screen Language Consistency

This is an overlay patch. Extract the ZIP at the repository root and allow it to overwrite:
app/src/main/java/com/topz/karaoke/ui/LyricsScreen.kt

Changes:
- Localizes the Add to Queue action for English and Taglish.
- Localizes ZIP source metadata and lyric-source labels.
- Localizes Key and Tempo controls (Taglish: Tono and Bilis).
- Keeps mic echo/reverb and MIDI terminology recognizable.

No playback, MIDI parsing, lyric timing/synchronization, audio controls, video background,
folder scanning, or backup/restore logic is intentionally changed.

After applying, run:
gradle assembleDebug --stacktrace

This patch has not been verified by a Gradle build in the user's repository. Please share
BUILD SUCCESSFUL or the complete error output before proceeding.
