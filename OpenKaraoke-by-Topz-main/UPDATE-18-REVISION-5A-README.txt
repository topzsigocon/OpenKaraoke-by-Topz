OpenKaraoke – Update 18 Revision 5A Hotfix
Floating Controller Drag Range Correction

Apply this hotfix AFTER Update 18 Revision 5.

Changed file:
- app/src/main/java/com/topz/karaoke/ui/FloatingController.kt

Fix:
- The closed 123 bubble is now constrained by its own small diameter, not by the much larger expanded panel dimensions.
- This restores nearly full-screen drag range for the bubble.
- When expanded, the panel remains constrained by its own dimensions so it stays within the display.
- Position persistence and the existing drag callbacks remain in place.

Build:
    gradle assembleDebug --stacktrace

This hotfix has not been built in this environment. Confirm with GitHub Actions/device testing.
