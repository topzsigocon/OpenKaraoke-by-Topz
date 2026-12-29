OpenKaraoke – Update 18 Revision 4
Vertical Space Optimization

Apply this patch over Update 18 Revision 3. Extract the ZIP at the repository
root and overwrite the matching source file.

Changes:
- Makes the numeric keypad use the full available vertical content area.
- Distributes all four keypad rows evenly to reduce the unused space below.
- Keeps clear horizontal and vertical spacing between keys.
- Preserves the unified panel size, Number/Search/Controls switching, dragging,
  resizing, opacity, and existing keypad actions.

Build/test:
  gradle assembleDebug --stacktrace

Please verify that all four keypad rows remain visible and comfortable to tap
at the current panel size. Also check Search and Controls to confirm the shared
outer panel remains unchanged.
