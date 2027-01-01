OpenKaraoke Update 07 - TXT entries backup + Settings localization

Apply this ZIP at the ROOT of the OpenKaraoke repository and allow files to overwrite.

Files updated:
- app/src/main/java/com/topz/karaoke/data/BackupManager.kt
- app/src/main/java/com/topz/karaoke/ui/KaraokeViewModel.kt
- app/src/main/java/com/topz/karaoke/ui/SettingsMore.kt

What changed:
1. Adds readable TXT backup and restore for app settings, queue, history, and favorites.
2. The TXT backup is saved at OpenKaraoke/openkaraoke-entries-backup.txt under the first available storage root.
3. Adds Export TXT and Import TXT controls under Settings > Backup and restore.
4. Keeps the existing ZIP backup and restore controls for compatibility.
5. Localizes the More Settings and backup labels for English / Taglish.

TXT format:
- UTF-8 plain text with [PREFERENCES], [QUEUE], [HISTORY], and [FAVORITES] sections.
- Song entries are stored as readable TSV rows.
- Importing a backup restores settings and the three saved entry lists. Close and reopen the app afterward.

Important:
- This patch does not modify audio playback, MIDI parsing, background video, folder selection, or scanning logic.
- Export TXT before reinstalling or making major changes. Keep a copy of the TXT file somewhere safe.
- Run: gradle assembleDebug --stacktrace
