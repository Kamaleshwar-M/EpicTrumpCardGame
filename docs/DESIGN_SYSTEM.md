# Design system

The UI uses `EpicTrumpTheme` and a small palette in `ui/EpicTrumpTheme.kt`:

| Name | Hex |
| --- | --- |
| Ink | `#101820` |
| Panel | `#1B252E` |
| Maroon | `#581D2B` |
| RoyalBlue | `#183B63` |
| Gold | `#D6B56D` |
| Bronze | `#8A6841` |
| Parchment | `#F3E9D2` |
| Muted | `#B7AA91` |
| Warning | `#E18A68` |

Screens generally use dark backgrounds, gold labels, parchment text, rounded Material surfaces and Material 3 controls. The source uses default Material typography. It has no custom font files, design token library, centralized spacing scale, adaptive layout system or design-tool exports.

Use the existing palette/theme and Material 3 conventions when editing UI. Keep synthetic-data labels visible. Contrast, accessibility/screen-reader behavior, device layout and animation performance have not been manually validated.

Active match surfaces include the selected mode and countdown (except Endless), a points/position/status scoreboard, and the leave confirmation. Final standings, winner and completion reason are rendered from the engine session. A preserved pot may still be shown when elimination or timer expiry ends the match; no UI outcome should resolve the multi-player Clash stalemate or missing-Rank timed tie.
