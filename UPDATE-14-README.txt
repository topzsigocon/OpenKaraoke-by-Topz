OpenKaraoke – Update 14: Microphone Preset Language Fix

Apply this ZIP at the repository root and allow overwrite.

Changed file:
app/src/main/java/com/topz/karaoke/ui/MicPanel.kt

Microphone preset names now follow the selected app language:
English: Room, Hall, Studio, Echo
Taglish: Kuwarto, Bulwagan, Studio, Echo

Only preset display labels were changed. The preset reverb/echo values,
sliders, microphone permission flow, audio engine, and playback behavior
were not changed.

Build:
gradle assembleDebug --stacktrace
