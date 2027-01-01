OpenKaraoke Language Hotfix 03

Fixes the Update 02 compile error: KaraokeViewModel was missing from the Update 02 overlay ZIP.

Apply this ZIP at the Android project root (the folder containing settings.gradle.kts), allowing it to overwrite the existing KaraokeViewModel.kt.
Then run: gradle assembleDebug --stacktrace

This file adds/contains appLanguage state and chooseAppLanguage() used by the language-aware UI files. It does not change audio playback or background video code.
