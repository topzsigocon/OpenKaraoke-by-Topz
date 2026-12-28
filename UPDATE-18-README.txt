OpenKaraoke – Update 18
Compact Floating Controller

Changed files:
- app/src/main/java/com/topz/karaoke/ui/FloatingController.kt
- app/src/main/java/com/topz/karaoke/ui/KaraokeViewModel.kt
- app/src/main/java/com/topz/karaoke/ui/SettingsExtras.kt
- app/src/main/java/com/topz/karaoke/data/SettingsStore.kt

What changed:
- Added an optional Compact Floating Controller layout, OFF by default.
- When enabled, the expanded panel uses a wide side-by-side layout with Number, Search, and Controls tabs.
- Number mode places the numeric keypad beside the song number display.
- Search mode places song results beside a built-in QWERTY keyboard. The search field is read-only so the Android keyboard does not appear.
- The built-in keyboard includes a numeric/symbol toggle, space, backspace, and clear.
- The existing song search, enqueue behavior, number lookup, keypad haptics, auto-add setting, and playback controls are reused.
- Added a separately saved panel background opacity setting (30–100%, default 90%).
- The original controller panel remains unchanged and is still used when the compact option is OFF.
- The floating bubble and expanded panel remain draggable using their existing drag areas.

Apply:
1. Extract this ZIP at the root of your OpenKaraoke repository.
2. Allow the four files above to overwrite their existing versions.
3. Run: gradle assembleDebug --stacktrace
4. Test with Compact floating controller OFF first, then turn it ON in Settings and test Number, Search, Controls, dragging, and opacity.

This is a source patch only. Build success and on-device behavior must be confirmed by your build/test.
