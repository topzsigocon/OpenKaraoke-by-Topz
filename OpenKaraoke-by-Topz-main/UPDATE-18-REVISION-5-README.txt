OpenKaraoke – Update 18 Revision 5
Floating Controller Position Persistence

PATCH CONTENTS
- app/src/main/java/com/topz/karaoke/ui/FloatingController.kt
- app/src/main/java/com/topz/karaoke/ui/KaraokeViewModel.kt
- app/src/main/java/com/topz/karaoke/data/SettingsStore.kt

WHAT CHANGED
- Saves the floating controller's X/Y position in density-independent pixels (dp).
- Restores the last saved position when the app/screen is recreated.
- Uses the same saved position for the closed 123 bubble and the expanded controller panel.
- Clamps the restored/dragged position to the current screen bounds, including after a screen-size/orientation change.
- Keeps the existing header drag behavior and compact-controller resize behavior.

APPLY
Option A: Extract this PATCH ZIP into the repository root and allow the three files to be overwritten.
Option B: Use the FULL REPOSITORY ZIP as a complete source snapshot instead. Do not apply both packages.

THEN BUILD
    gradle assembleDebug --stacktrace

NOTES
- This persists the controller position when navigating within the app, returning to the app, or restarting it.
- It does not turn the controller into an Android system overlay above other apps; that would require a separate overlay-service/permission feature.
- The build has not been run in this environment. Verify with your GitHub Actions/Gradle build before treating the update as passed.
