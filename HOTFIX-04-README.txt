OPENKARAOKE ENGLISH/TAGLISH — HOTFIX 04

Cause:
KaraokeViewModel now calls SettingsStore.getAppLanguage() and setAppLanguage(), but the reverted base repository does not yet contain those two methods.

Apply:
1. Extract this ZIP at the root of your OpenKaraoke repository.
2. Allow it to overwrite the matching SettingsStore.kt file.
3. Run: gradle assembleDebug --stacktrace

This patch adds only persistent app-language preference methods. The default is ENGLISH. It does not modify playback, folder scanning, or background-video code.
