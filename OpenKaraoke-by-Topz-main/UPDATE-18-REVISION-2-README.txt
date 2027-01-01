OpenKaraoke – Update 18 Revision 2
Internal layout refinement for the Compact Floating Controller

Apply this patch over the previous Update 18 Unified & Resizable Panel revision.
Extract this ZIP at the repository root and allow the four source files to overwrite
matching files.

Changes in this revision:
- Gives the controller header its own high-opacity navy strip so the title and close
  control remain readable over moving lyrics and background video.
- Simplifies the compact search keyboard to three character rows plus one utility row.
  This increases key height and touch area while retaining ABC/123, backspace, space,
  clear, and enter controls.
- Keeps the existing shared outer panel dimensions and position across Number, Search,
  and Controls modes.
- Keeps the existing resize handle, header drag behavior, and adjustable panel opacity.

No other application features are intentionally changed.

Build/test:
  gradle assembleDebug --stacktrace

Please test Number, Search, Controls, keyboard input, resizing, dragging, and opacity.
