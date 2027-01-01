OpenKaraoke Update 09 - Navigation and Library language polish

Apply this ZIP at the ROOT of the OpenKaraoke repository and allow the two Kotlin files to overwrite.

Files updated:
- app/src/main/java/com/topz/karaoke/ui/KaraokeRoot.kt
- app/src/main/java/com/topz/karaoke/ui/LibraryScreen.kt

Changes:
1. Localizes the bottom navigation labels in Taglish (Library -> Mga Kanta; Settings -> Mga Setting). English labels remain unchanged.
2. Completes Taglish wording in the Library search hint, Recent filter, result summaries, ZIP song count note, and Clear History action.
3. Keeps all filtering, searching, navigation, playback status, queue, and song actions unchanged.

Preserved:
- TXT backup and restore from Update 07.
- Existing ZIP backup and restore.
- Audio playback, MIDI, SoundFont loading, background video import and enable/disable, folder selection, and scanning.

Build:
  gradle assembleDebug --stacktrace

After building, switch between English and Taglish and check the bottom navigation and Library screen. Also verify that the TXT backup/restore controls from Update 07 remain available.
