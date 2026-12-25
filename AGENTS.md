# Agent instructions

This file is the working guide for coding agents in EPIC TRUMP. Follow it before making project changes. The human-readable entry point is [README.md](README.md); the full documentation map is [docs/README.md](docs/README.md).

## Read first

For a source change, read these in order:

1. [Project README](README.md) and [documentation index](docs/README.md).
2. [Implementation status](docs/project/IMPLEMENTATION_STATUS.md) and [project structure](docs/architecture/PROJECT_STRUCTURE.md).
3. [Architecture overview](docs/architecture/APPLICATION_ARCHITECTURE.md), [game engine architecture](docs/architecture/GAME_ENGINE_ARCHITECTURE.md), and [game rules](docs/gameplay/GAME_RULES.md).
4. The relevant screen, catalogue, setup, or QA documents linked from the index.
5. Relevant source and tests.

Source code and owner-approved rules are authoritative. Documentation is not proof that behavior was compiled or run. Never silently resolve a gameplay ambiguity.

## Project state

EPIC TRUMP is an Android app project with a pure Kotlin rules engine and Jetpack Compose presentation. The current experience is a single-device preview with Single Player AI. Multiplayer is not connected to transport. Production Rank/value assignments and character art remain unapproved or absent. Check the implementation status before relying on any feature claim.

## Architecture boundaries

- Domain models and rules live under app/src/main/java/com/epictrump/app/domain. Keep the game engine independent of Compose, Android, and networking.
- GameEngine owns gameplay transitions. HostCommandProcessor is the command boundary and authoritative session owner for the preview.
- Compose renders state and submits actions. It must not determine winners, mutate card ownership separately, or create a duplicate rules implementation.
- AI decisions use only the redacted AiDecisionView; never pass AI agents a GameSession, opponents’ cards, or hidden future decks. AI actions go through the same host processor and engine as human actions.
- Catalogue identities belong in data/EpicTrumpCatalogue.kt. Synthetic demonstration values belong in PreviewCardFactory; they are not final catalogue data.
- Do not claim there is a ViewModel, persistence layer, dependency injection system, repository layer, network adapter, or online multiplayer unless source actually implements it.

## Rules that require owner approval to change

- Deck totals and equal dealing follow [GAME_RULES.md](docs/gameplay/GAME_RULES.md).
- Preparation lasts 45 seconds. Numbered cards sort first in ascending order; unnumbered cards keep their original relative order; the deck locks at expiry.
- Rank is separate from POWER, SPEED, WISDOM, STRATEGY, COURAGE, and DEVOTION. Rank 1 calls first.
- The caller chooses an attribute; highest value wins the round and accumulated pot. Only tied players take part in repeated Clash. The winner calls next.
- Confirmed leave/elimination and exhaustion behavior must follow the written rule and engine state. Preserve unresolved Clash pot cases; do not invent an outcome.
- All 100 character names and epic groupings are fixed. Story-based Rank and attribute proposals remain review-only until approved. Do not copy them into production data or label preview values as final.

## Change and validation rules

- Keep changes scoped. Do not add networking, billing, advertising, online matchmaking, or new gameplay features without an explicit task.
- Avoid new dependencies and unnecessary architecture changes.
- Update the relevant topic documentation and [CHANGELOG.md](CHANGELOG.md) for meaningful changes. Mark features accurately as implemented, preview-only, proposed, unresolved, or verified.
- Do not run builds, tests, or launch the app/emulator unless the user asks or authorizes it. State clearly what was and was not validated.
- Review git status and the diff before preparing a handoff. Do not commit or push unless the user explicitly authorizes that operation.
- Do not add secrets, local.properties, build outputs, or machine-specific paths to Git.