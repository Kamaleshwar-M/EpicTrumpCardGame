# Documentation index

Start with [project overview](PROJECT_OVERVIEW.md), [technology](TECH_STACK.md), [application architecture](APPLICATION_ARCHITECTURE.md), [system architecture](SYSTEM_ARCHITECTURE.md), and the root [README](../README.md). Contributor constraints are in [AGENTS.md](../AGENTS.md).

## Rules and gameplay
- [Owner rules](../GAME_RULES.md), [game flow](GAME_FLOW.md), [deck configuration](DECK_CONFIGURATION.md), [preparation](PREPARATION_RULES.md), [normal rounds](NORMAL_ROUND.md), [Clash](CLASH_RULES.md), [edge cases](EDGE_CASES.md), [navigation](NAVIGATION_FLOW.md).
- [Engine architecture](../GAME_ENGINE_ARCHITECTURE.md) documents the pure Kotlin engine, authoritative host processor, revision/idempotency boundary, elimination/excluded-card ownership, timed modes, points and Rank limitations.
- [UI screen specification](../UI_SCREEN_SPECIFICATION.md) tracks source-wired screens and preview limitations.

## Catalogue, artwork, scoring
- [Agreed 100-character catalogue](CHARACTER_CATALOGUE.md), [catalogue format](../CARD_CATALOGUE_FORMAT.md), [attribute system](ATTRIBUTE_SYSTEM.md), [card design](CARD_DESIGN_SPECIFICATION.md).
- [Story-based Rank methodology](../RANKING_METHODOLOGY.md), [seven-character benchmark](RANKING_BENCHMARK.md), and complete 100-character Rank proposals ([JSON](global_ranking_proposals.json), [review table](global_ranking_proposals.md)); every proposed global Rank remains `OWNER_REVIEW_REQUIRED` and outside production data.
- [Artwork guidelines and Compose sizing audit](ARTWORK_GUIDELINES.md), [100-entry artwork manifest](ARTWORK_MANIFEST.md), [individual prompt briefs](CHARACTER_ARTWORK_PROMPTS.md). Current generated/integrated art count is zero; the proposed 2:3 source spec still needs approval.
- [Scoring methodology](../ATTRIBUTE_SCORING_METHODOLOGY.md), [seven benchmark proposals](ATTRIBUTE_SCORING_BENCHMARK.md), [data-only JSON](scoring/benchmark_proposals.json). All proposed values require owner review; remaining 93 are intentionally unscored.

## Development, QA, release
- [Project structure](PROJECT_STRUCTURE.md), [data flow](DATA_FLOW.md), [architecture decisions](ARCHITECTURE_DECISIONS.md), [tech stack](TECH_STACK.md).
- [Test strategy](../TEST_STRATEGY.md), [test scenarios](TEST_SCENARIOS.md), [manual QA guide](MANUAL_TESTING_GUIDE.md), [regression checklist](REGRESSION_CHECKLIST.md), [bug report template](BUG_REPORT_TEMPLATE.md).
- [Developer setup](DEVELOPER_SETUP.md), [phone setup](ANDROID_PHONE_SETUP.md), [build/install](BUILD_AND_INSTALL_GUIDE.md), [debugging](DEBUGGING_GUIDE.md), [release](RELEASE_GUIDE.md).
- [Implementation status](../IMPLEMENTATION_STATUS.md), [known limitations](../KNOWN_LIMITATIONS.md), [troubleshooting](TROUBLESHOOTING.md), [glossary](GLOSSARY.md), [roadmap](ROADMAP.md), [changelog](../CHANGELOG.md).
- Future designs: [local multiplayer](../LOCAL_MULTIPLAYER_DESIGN.md), [network protocol](../NETWORK_PROTOCOL.md), [monetization](../MONETIZATION_DESIGN.md).

Validation claims are date- and evidence-specific. Documentation describing source behavior does not imply a build, test, device run, or runtime check.


