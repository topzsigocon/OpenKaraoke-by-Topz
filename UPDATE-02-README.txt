OpenKaraoke - Update 02: English / Taglish UI expansion

Base: OpenKaraoke-Language-Foundation.zip supplied in this conversation.

Included changes:
- Added uiText() localization helper.
- Expanded English-default / Taglish-optional UI text in Settings, advanced settings,
  Library, and the main navigation / now-playing status.
- Kept the existing language preference key and selection behavior.
- Kept existing background-video folder selection, scan count, enabled switch,
  and playback-related settings untouched.

Patch installation:
1. Make a backup of your current project.
2. Extract this ZIP at the project root, allowing the app/src/... files to merge.
3. Build with your usual Android/Gradle workflow.

Validation note:
- Static source checks were performed in this environment.
- Android Gradle build was not run here because the supplied archive does not include
  the Gradle wrapper and no Gradle executable is available in this environment.
- Please run assembleDebug in your environment and share any build error output.
