# Attribute system

The catalogue currently defines six keys and labels: `POWER`, `SPEED`, `WISDOM`, `STRATEGY`, `COURAGE`, and `DEVOTION`. Create no additional gameplay attributes without owner approval. Rank is a separate globally unique positive integer in the approved 1–100 range; it selects the initial caller and breaks timed points ties. It is not one of the six round attributes and is not compared during normal rounds. All 100 production ranks remain unassigned; separate proposed values are in the review-only global ranking dataset.

`GameEngine` receives an attribute key, checks that it is nonblank and present on each participating card, and compares integer values. `CharacterCard` requires a nonempty attribute map with nonblank keys. No final value bounds, formula, rank ordering policy, or balance data has been approved.

Production `CatalogueCharacter` rank and values are `null`. `PreviewCardFactory` generates deterministic temporary integer values (including a scripted POWER path) to demonstrate engine transitions. Preview numbers and ranks must remain visibly labelled and must never be treated as final game data.

## Evidence-based proposal status
The proposed source standard is Valmiki Ramayana for Ramayana characters and Vyasa Mahabharata for Mahabharata characters. Proposed definitions and calibration are documented in [ATTRIBUTE_SCORING_METHODOLOGY.md](../ATTRIBUTE_SCORING_METHODOLOGY.md). Seven draft benchmarks are in [the benchmark review](ATTRIBUTE_SCORING_BENCHMARK.md); every proposed value is `OWNER_REVIEW_REQUIRED`, none is runtime data, and the remaining 93 have not been scored pending owner review. Rank remains separate.
