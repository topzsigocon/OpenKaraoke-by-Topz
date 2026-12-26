OpenKaraoke – Update 17
Customization & Personalization Foundation

Changed file:
app/src/main/java/com/topz/karaoke/ui/SettingsScreen.kt

What changed:
- Added a dedicated Customization & Personalization section heading and description.
- Grouped the existing Karaoke Mode, lyrics appearance, floating bubble, audio,
  library, and playback settings under this section visually.
- Kept existing settings, defaults, and controls intact.
- No changes were made to floating controller or expanded-panel drag behavior.
- No placeholder switches or non-functional controls were added.

Apply:
1. Extract this ZIP at the root of your OpenKaraoke repository.
2. Allow it to overwrite the existing SettingsScreen.kt.
3. Run: gradle assembleDebug --stacktrace

This is a source patch only; build success must be confirmed by your build.
