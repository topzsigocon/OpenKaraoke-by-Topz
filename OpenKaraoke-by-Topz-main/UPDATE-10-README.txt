OpenKaraoke Update 10 - Queue and Karaoke screen localization

Apply this ZIP at the ROOT of the OpenKaraoke repository and allow the two Kotlin files to overwrite.

Files updated:
- app/src/main/java/com/topz/karaoke/ui/QueueScreen.kt
- app/src/main/java/com/topz/karaoke/ui/KaraokeScreen.kt

Changes:
1. Adds English / Taglish labels and empty-state messages to the Queue screen.
2. Localizes Karaoke Mode helper messages and the queue preview dialog.
3. English remains the default; Taglish follows the saved language selection.
4. Song titles, artist names, song numbers, queue ordering, playback controls, and video rendering are unchanged.

Preserved: audio playback, MIDI, SoundFont loading, background video import and enable/disable, folder selection/scanning, and ZIP/TXT backup and restore.

Build: gradle assembleDebug --stacktrace

After building, switch between English and Taglish. Check Queue and Karaoke Mode, including the queue preview dialog.
