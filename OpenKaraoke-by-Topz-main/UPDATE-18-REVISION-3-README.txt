OpenKaraoke – Update 18 Revision 3
Numeric keypad spacing refinement

Apply this patch over Update 18 Revision 2. Extract the ZIP at the repository root
and overwrite the matching source file.

Changes:
- Adds clear horizontal spacing between numeric keypad buttons.
- Adds clear vertical spacing between numeric keypad rows.
- Keeps all keypad buttons evenly sized within the existing keypad area.
- Does not change the unified panel dimensions, mode switching, dragging,
  resizing, opacity, or keypad actions.

Build/test:
  gradle assembleDebug --stacktrace

Please verify the Number mode on the device, especially touch accuracy and that
all four keypad rows remain visible at the selected panel size.
