# Instructions for coding agents

## Project identity and stage
EPIC TRUMP is a Kotlin Android card-game project inspired by Ramayana and Mahabharata characters. Its intended experience is a 2–4 player, host-authoritative Top Trumps style game. The current app is a single-device engine-backed preview with Single Player AI opponents and a disconnected Multiplayer preview. It is not connected multiplayer and is not release-ready.

## Required reading order
Before changing source, read these in order:
1. `AGENTS.md`.
2. `README.md`.
3. `docs/README.md`.
4. `docs/PROJECT_OVERVIEW.md`.
5. `docs/TECH_STACK.md`.
6. `docs/APPLICATION_ARCHITECTURE.md` and `GAME_ENGINE_ARCHITECTURE.md`.
7. `GAME_RULES.md`.
8. The relevant UI specification or supporting rule page.
9. `TEST_STRATEGY.md` and `IMPLEMENTATION_STATUS.md`.

Read other indexed documents as relevant. Source code and owner-approved rules outrank descriptive documentation when reporting a mismatch. Never silently resolve a rule ambiguity.

## Architecture boundaries
- Compose screens render and collect user actions. Navigation and the current preview session holder live in `ui/navigation/EpicTrumpApp.kt`.
- `GameSession` and other domain records are the gameplay state. `GameEngine` performs deterministic pure Kotlin transitions. `HostCommandProcessor` serializes host commands, checks revisions and command IDs, and owns the current session in the preview.
- UI must not calculate winners, mutate card ownership independently, or create a second gameplay rules implementation. Show results from `RoundRecord` and current session snapshots.
- Catalogue metadata belongs in `data/EpicTrumpCatalogue.kt`; synthetic values belong only in `PreviewCardFactory`. The catalogue is not approved final game data.
- AI decisions must use `AiDecisionView` only. Do not pass `GameSession`, opponent cards, or hidden future decks directly to `AiPlayerAgent`. AI returns existing `HostAction` commands and must use the same processor/engine as human players.
- Keep the domain independent of Compose, Android APIs, and transport. Future networking should adapt authenticated commands to `HostCommandProcessor`, not replace gameplay rules.
- There is no ViewModel, dependency injection, persistence, repository layer, or network adapter today. Do not claim these exist.

## Rules that require owner approval to change
- Two players: 50–100 total cards, even totals. Three players: 75–99, multiples of three. Four players: exactly 100. Distribution is equal.
- Preparation lasts 45 seconds. Numbered cards sort first in ascending order; unnumbered cards preserve their relative order. The deck locks when preparation expires.
- Rank is separate from the six configurable gameplay attributes. Rank 1 determines the initial caller.
- The caller chooses an attribute. The highest value wins; the winner receives all round and accumulated pot cards at the back and calls next.
- A top-value tie moves played cards into the pending pot. Only tied players participate in repeated Clash; the first valid host-accepted claim receives attribute selection. The final winner receives the whole pot.
- Confirmed leave excludes the player's remaining deck; cards already in the pending pot stay there. Zero-card players are eliminated; one active player wins automatically. A Clash with fewer than two tied active participants while multiple players remain stops with a preserved pot and an owner decision.
- The global Rank range 1–100 is owner-specified. The owner has authorized proposals for all 100 characters after reviewing the seven-character benchmark gate; keep every story-based proposal `OWNER_REVIEW_REQUIRED` and separate from production Rank data. Stat values and artwork remain provisional or missing. The confirmed zero-card elimination rule applies after a reveal. Only the multiple-active-player Clash stalemate remains unresolved; do not invent a pot winner.

## Development constraints
Do not redesign working architecture, change the supplied 100 names/grouping, add client-side winner logic, introduce networking before the owner authorizes that milestone, or add billing/ads outside an authorized task. Do not introduce copyrighted artwork. Avoid replacing unrelated user edits. Make only task-scoped changes. Build/test only when the user authorizes or asks for validation; never claim validation that did not occur. Do not launch an app/emulator without authorization.

## Coding and documentation conventions observed
- Kotlin files use packages under `com.epictrump.app`; domain, data, UI navigation and screen code are separated by package.
- Types use PascalCase; functions and properties use lower camelCase. Domain data is represented with Kotlin data classes/enums and transitions return `EngineResult`.
- Compose entry functions are `@Composable`; local presentation state uses Compose state. There is no app-wide ViewModel convention.
- Keep user-visible content clearly labelled when it is preview-only. Surface recoverable errors instead of silently dropping failed domain operations.
- Dependencies are declared in `app/build.gradle.kts`; there is no version catalog. Preserve pinned versions and avoid unnecessary dependencies.
- Tests are JUnit 4 pure JVM tests under `app/src/test/java`; assertions are deterministic and use seeded `Random` where shuffle order matters.
- Markdown uses relative links, states whether behavior is source-inspected or validated, and distinguishes implemented, preview, planned, and unresolved work.

## Change records and Git handoff
For meaningful work, update the relevant indexed documentation and add a `CHANGELOG.md` entry describing purpose, files, tests/builds actually run, and outstanding issues. Before staging, review `git status` and diffs so unrelated edits are not included. Report exact review, stage, commit, and push commands, substituting the user's actual remote/branch where repository settings do not establish them.

## Exit, artwork, and scoring work
- Confirmed gameplay exit sends `HostAction.RequestElimination` through `HostCommandProcessor`. The engine excludes the leaver’s remaining deck, preserves cards already in the pending pot, marks the player eliminated, and automatically wins the sole remaining active player. A Clash stalemate with fewer than two tied active players and multiple active players remains unresolved; preserve the pot.
- Home/Back confirmation cancellation must be state-neutral. Commands must be submitted once and through the existing host processor. Do not add screen-local elimination logic.
- Artwork IDs and paths come from `EpicTrumpCatalogue`; assets target `app/src/main/assets/cards/<catalogue-id>.webp`. Missing art must use `CharacterArtwork` fallback. Never label prompts as generated images.
- Attribute scoring uses Valmiki Ramayana/Vyasa Mahabharata as documented; the seven attribute benchmark proposals are `OWNER_REVIEW_REQUIRED`, so do not score the remaining 93 until the owner reviews that benchmark. Story-based Rank proposals are separate from attribute scores; a complete 100-character Rank proposal set now exists and remains review-only. Do not add proposals to production catalogue or synthetic preview attribute values.
- Keep `docs/README.md`, root status, rules, changelog, artwork manifest, scoring methodology/benchmark, and relevant UI/architecture docs consistent. State whether validation actually ran; current task forbids running builds/tests/app/emulator.
