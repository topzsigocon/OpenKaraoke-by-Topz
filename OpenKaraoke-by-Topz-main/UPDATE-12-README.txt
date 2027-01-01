OpenKaraoke — Update 12: Floating Controller Localization Completion

Scope:
- Completes the English / Taglish language switch for the Floating Controller queue count.
- English label: "Queue: [count]"
- Taglish label: "Pila: [count]"

Installation:
1. Back up your current project.
2. Extract this ZIP at the repository root.
3. Allow the existing FloatingController.kt file to be overwritten.
4. Run: gradle assembleDebug --stacktrace

This is a focused UI-text-only update. It does not change playback, MIDI,
SoundFont, keypad behavior, search, queue operations, controller dragging,
bubble opacity/fade, background video, folder scanning, or TXT/ZIP backup
and restore functionality.

Build status: Not run in this environment. Please confirm using your GitHub Actions build.
