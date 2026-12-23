OpenKaraoke – English / Taglish UI Update 05

Purpose:
- Extend the existing English-default / Taglish-option localization to the Karaoke screen,
  Lyrics screen, Queue screen, floating controller, microphone panel, and folder picker.
- Preserve the existing app layout and behavior. This update changes UI text only.

Apply:
1. Extract this ZIP at the root of the OpenKaraoke repository.
2. Allow the seven files under app/src/main/java/com/topz/karaoke/ui/ to overwrite existing files.
3. Run: gradle assembleDebug --stacktrace

Important:
- This is an incremental overlay and assumes Update 02 plus Hotfix 03 and Hotfix 04
  have already been applied, including the existing appLanguage property and uiText helper.
- No audio engine, MIDI parser, storage scanning logic, video background implementation,
  import behavior, or playback logic is intentionally changed.
- The build has not been run in this packaging environment. Please verify with your
  repository's Gradle workflow and share the log if any compile error appears.
