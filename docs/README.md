# Documentation index

This page is the map for EPIC TRUMP documentation. Start with the root [README](../README.md) for a project overview or [AGENTS.md](../AGENTS.md) for coding-agent instructions.

## Architecture

- [Project structure](architecture/PROJECT_STRUCTURE.md)
- [Technology stack](architecture/TECH_STACK.md)
- [Application architecture](architecture/APPLICATION_ARCHITECTURE.md)
- [Game engine architecture](architecture/GAME_ENGINE_ARCHITECTURE.md)
- [Android architecture notes](architecture/ANDROID_ARCHITECTURE.md)
- [System architecture](architecture/SYSTEM_ARCHITECTURE.md)
- [Data flow](architecture/DATA_FLOW.md)
- [Architecture decisions](architecture/ARCHITECTURE_DECISIONS.md)

## Gameplay and UI

- [Owner-approved game rules and unresolved decisions](gameplay/GAME_RULES.md)
- [UI screen specification](gameplay/UI_SCREEN_SPECIFICATION.md)
- [Game flow](gameplay/GAME_FLOW.md)
- [Deck configuration](gameplay/DECK_CONFIGURATION.md)
- [Preparation](gameplay/PREPARATION_RULES.md)
- [Normal rounds](gameplay/NORMAL_ROUND.md)
- [Clash](gameplay/CLASH_RULES.md)
- [Edge cases](gameplay/EDGE_CASES.md)
- [Navigation flow](gameplay/NAVIGATION_FLOW.md)

## Catalogue, Rank, attributes, and artwork

- [Character catalogue](catalogue/CHARACTER_CATALOGUE.md)
- [Catalogue format](catalogue/CARD_CATALOGUE_FORMAT.md)
- [Rank methodology](catalogue/RANKING_METHODOLOGY.md) · [seven-character benchmark](catalogue/RANKING_BENCHMARK.md)
- [100-character Rank proposal table](catalogue/global_ranking_proposals.md)
- [Machine-readable Rank proposals](catalogue/global_ranking_proposals.json)
- [Attribute system and scoring methodology](catalogue/ATTRIBUTE_SYSTEM.md) · [scoring methodology](catalogue/ATTRIBUTE_SCORING_METHODOLOGY.md) · [benchmark proposals](catalogue/ATTRIBUTE_SCORING_BENCHMARK.md)
- [Artwork guidelines](catalogue/ARTWORK_GUIDELINES.md) · [manifest](catalogue/ARTWORK_MANIFEST.md) · [prompt briefs](catalogue/CHARACTER_ARTWORK_PROMPTS.md)
- [Card design](catalogue/CARD_DESIGN_SPECIFICATION.md)

Data files: [Rank benchmark metadata](catalogue/ranking_benchmark.json) and [attribute benchmark proposals](catalogue/scoring/benchmark_proposals.json). Proposed Rank and attribute data is review-only. It is not approved production data. The catalogue currently has no integrated character artwork.

## Development and QA

- [Developer setup](development/DEVELOPER_SETUP.md)
- [Android phone setup](development/ANDROID_PHONE_SETUP.md)
- [Build and install](development/BUILD_AND_INSTALL_GUIDE.md) · [build/release notes](development/BUILD_AND_RELEASE_GUIDE.md)
- [Test strategy](development/TEST_STRATEGY.md) · [test scenarios](development/TEST_SCENARIOS.md)
- [Manual QA guide](development/MANUAL_TESTING_GUIDE.md) · [regression checklist](development/REGRESSION_CHECKLIST.md)
- [Debugging](development/DEBUGGING_GUIDE.md) · [troubleshooting](project/TROUBLESHOOTING.md)
- [Bug report template](development/BUG_REPORT_TEMPLATE.md)
- [Release guide](development/RELEASE_GUIDE.md)

## Project status and future design notes

- [Implementation status](project/IMPLEMENTATION_STATUS.md)
- [Known limitations](project/KNOWN_LIMITATIONS.md)
- [Requirements](project/PROJECT_REQUIREMENTS.md)
- [Roadmap](project/ROADMAP.md)
- [Glossary](project/GLOSSARY.md)
- [Local multiplayer proposal](project/LOCAL_MULTIPLAYER_DESIGN.md) · [network protocol proposal](project/NETWORK_PROTOCOL.md)
- [Monetization proposal](project/MONETIZATION_DESIGN.md)

Feature descriptions in documentation are not runtime evidence. Validation claims must say whether a build, test, device install, or runtime check actually occurred.