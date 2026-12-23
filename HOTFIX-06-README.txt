OpenKaraoke English-Taglish Hotfix 06

Fixes the Update 05 Kotlin compile error in LyricsScreen.kt.
PlayerControls already receives the language as its `language` parameter;
this patch uses that parameter instead of the out-of-scope `vm` reference.

Apply this ZIP at the repository root and overwrite the file when prompted.
Then run: gradle assembleDebug --stacktrace

No playback, audio engine, background video, import, or folder-scanning logic is changed.
