OpenKaraoke – Hotfix 11A (Update 11 compile fix)

PURPOSE
Fixes the two unresolved `vm` references reported by Gradle in LyricsScreen.kt.

CHANGES
Inside PlayerControls, the Key and Tempo labels now use the existing `language` parameter, matching the function signature. No playback, transpose, tempo, lyric synchronization, MIDI, SoundFont, backup/restore, video, or folder logic is changed.

INSTALLATION
1. Extract this ZIP at the root of the OpenKaraoke repository.
2. Allow overwrite of app/src/main/java/com/topz/karaoke/ui/LyricsScreen.kt.
3. Run: gradle assembleDebug --stacktrace

This patch is limited to the two reported compile errors. Build success must be confirmed by your GitHub Actions run.
