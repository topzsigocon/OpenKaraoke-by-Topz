OpenKaraoke – Update 18 Revision: Unified, Resizable Compact Floating Controller

BASELINE
Apply this revision on top of the previously tested Update 18 patch, using the same Checkpoint 17 source archive as its base. This revision corrects the oversized panel and mode-to-mode layout jumps seen in testing.

FILES
- app/src/main/java/com/topz/karaoke/ui/FloatingController.kt
- app/src/main/java/com/topz/karaoke/ui/KaraokeViewModel.kt
- app/src/main/java/com/topz/karaoke/data/SettingsStore.kt
- app/src/main/java/com/topz/karaoke/ui/SettingsExtras.kt

CHANGES
- Number, Search, and Controls now share one fixed outer panel frame and content viewport. Switching tabs changes only the content, not the panel dimensions or position.
- Number display and keypad are vertically centered and aligned side by side.
- Search keeps song results and its built-in QWERTY/numeric keyboard side by side.
- Panel width and height are responsive to the current screen, with a smaller default size than the first Update 18 attempt.
- Drag the header to move the panel. Drag the bottom-right corner handle to resize it.
- The chosen panel dimensions are saved automatically and restored on later use.
- Background opacity remains adjustable in Settings.
- The compact controller remains optional and OFF by default. The original controller remains available when the option is OFF.

APPLY
1. Extract this ZIP into the repository root and overwrite the listed files.
2. Commit the changes to your repository.
3. Run: gradle assembleDebug --stacktrace
4. Test Number → Search → Controls switching, panel dimensions, number alignment, search keyboard, moving the panel, resizing from the bottom-right corner, opacity, and the OFF/default fallback.

IMPORTANT
This patch is based on the previously tested Update 18 implementation. It does not replace the Checkpoint 17 baseline or remove existing controller behavior. Do not apply it to a different source version without checking the listed files first.
