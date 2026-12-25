# Card catalogue format

`app/src/main/java/com/epictrump/app/data/EpicTrumpCatalogue.kt` is the presentation catalogue source. It contains 100 owner-supplied names: 50 Ramayana and 50 Mahabharata. IDs are generated from the epic and lowercase name slug, with underscores. Asset paths are `cards/<id>.webp`.

`CatalogueCharacter` has `id`, `name`, `epic`, `artworkAsset`, nullable `rank`, and a map of the six attribute keys to nullable integers. The production catalogue leaves Rank and gameplay values unset for all 100 characters. The approved global Rank range is 1–100. `validateRanks` and `RankCatalogueValidator` reject missing, duplicate, non-positive, or out-of-range values and require exactly 100 unique character IDs; they do not assign ranks. A separate [machine-readable global Rank proposal dataset](docs/global_ranking_proposals.json) and [readable proposal table](docs/global_ranking_proposals.md) contain a complete proposed permutation; every entry is `OWNER_REVIEW_REQUIRED` and none is runtime data. The seven benchmark cohort positions preserve their relative order in that global dataset. The existing validator accepts rank entries as input, but the proposal file is not wired into production or runtime validation. `EpicTrumpCatalogueTest` checks counts, grouping, unique IDs/name+epic pairs, missing production ranks, and Rank validation.

The domain `CharacterCard` requires a positive rank and non-empty integer attributes. `PreviewCardFactory` creates deterministic synthetic values only to let the engine drive a presentation preview. They are not approved production data. No final attribute range, rank assignment, or scoring balance has been supplied. No artwork files are in the inspected source tree.

See [character catalogue](docs/CHARACTER_CATALOGUE.md), [attribute system](docs/ATTRIBUTE_SYSTEM.md), and [artwork guidance](docs/ARTWORK_GUIDELINES.md).

## Proposed scoring record
Seven draft benchmark values currently live only in `docs/scoring/benchmark_proposals.json`, with episode rationales in `docs/ATTRIBUTE_SCORING_BENCHMARK.md`. Records are non-production, rank remains separate, and every score is `OWNER_REVIEW_REQUIRED`. No scoring proposal is integrated into the runtime catalogue. Do not add the remaining 93 before the owner reviews the benchmark calibration.
