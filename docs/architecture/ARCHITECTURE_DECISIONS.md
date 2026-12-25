# Architecture decisions and observed choices

This record distinguishes source-observed choices from documented historical rationale. The repository contains no prior formal ADR series, so rationale below is not presented as a claim about why an earlier developer originally chose it.

| Observed choice | Evidence / practical effect | Historical rationale |
| --- | --- | --- |
| One Android app module with package separation | Gradle includes `:app`; source packages are `domain`, `data`, and `ui` | Not recorded |
| Pure Kotlin rules engine | `GameEngine`, models, configuration and processor do not import Android/Compose | Transport/UI independence is stated in current architecture docs; original decision record absent |
| Host command processor owns current preview session | Synchronized `process`, revisions and command IDs; UI reads `snapshot()` | Explicit transport-independent command boundary in source docs; historical record absent |
| Compose Navigation and local Compose state | One `EpicTrumpApp` graph, no ViewModel or DI | Not recorded |
| Presentation catalogue separate from temporary engine cards | Owner values remain nullable; preview factory generates synthetic data | Explicitly avoids treating demo data as final; historical record absent |
| Local asset names use `<id>.webp` | Catalogue generates `cards/<id>.webp`; loader has a fallback | Exact dimensions and art rights are not specified |
| AGP 9 built-in Kotlin with Compose compiler plugin | Root/app Gradle files; redundant Kotlin Android plugin was removed and a debug build succeeded | Current compatibility fix recorded in CHANGELOG |

Items requiring future decisions include persistence schema/ownership, how to represent authenticated remote players, asset dimension/crop policy, and the unresolved exhaustion rules. See [known limitations](../project/KNOWN_LIMITATIONS.md) and [game rules](../gameplay/GAME_RULES.md).
