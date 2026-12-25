# Attribute scoring methodology

## Approval boundary

This method is a proposal for owner review. It is **not approved production balance data**. The seven benchmark characters are the only scored characters at this stage. The remaining 93 must not be scored with this method until the owner reviews and approves (or revises) the benchmarks and calibration. Every proposed record uses `OWNER_REVIEW_REQUIRED`. Do not import these proposals into `EpicTrumpCatalogue` or `PreviewCardFactory`.

## Source standard

Use Valmiki's *Ramayana* for Ramayana catalogue characters and Vyasa's *Mahabharata* for Mahabharata characters. For initial English-language checking, the research notes cite Ralph T. H. Griffith's complete *Ramayana* translation and Kisari Mohan Ganguli's complete *Mahabharata* translation. These translations are finding aids, not substitutes for a Sanskrit critical-text decision. The project has not selected one critical edition, translation, or treatment of contested passages as its canonical scoring edition. Resolve that before final scoring. Use the same narrative baseline for every character within an epic; do not blend later devotional traditions, regional retellings, adaptations, or fan rankings.

Reference starting points: [Griffith's Valmiki Ramayana at Project Gutenberg](https://www.gutenberg.org/files/24869/24869-h/24869-h.html); [Ganguli's Mahabharata at Sacred Texts](https://sacred-texts.com/hin/maha/index.htm); [Bombay Indology Mahabharata critical-edition e-text](https://bombay.indology.info/mahabharata/welcome.html). Exact sarga/parva/section references should be recorded only after checking the chosen text. The benchmark notes use episode descriptions and omit unverified verse numbers.

## Attribute meanings

- **POWER:** demonstrated physical strength and destructive capability.
- **SPEED:** demonstrated movement, agility, reaction, and combat speed; a vehicle's speed is not the character's.
- **WISDOM:** knowledge, judgment, understanding, and decisions.
- **STRATEGY:** tactical planning, battlefield intelligence, and anticipation. Keep this distinct from general wisdom.
- **COURAGE:** bravery and willingness to face danger or sacrifice.
- **DEVOTION:** demonstrated loyalty, dedication, or spiritual commitment. Keep this distinct from bravery.

Rank remains a separate field and is not a seventh attribute.

## Proposed shared calibration

Scores measure demonstrated capacity within the narrative, not moral worth, fame, royal status, or divinity. Apply identical thresholds across both epics and score only textual evidence:

| Range | Proposed interpretation |
| --- | --- |
| 1–19 | Very limited demonstrated evidence/capacity |
| 20–39 | Limited |
| 40–59 | Moderate, mixed, or sparse evidence |
| 60–74 | Strong but bounded evidence |
| 75–84 | Exceptional demonstrated capacity |
| 85–94 | Extraordinary, repeated or decisive evidence |
| 95–100 | Rare, outstanding evidence explicitly supported by major episodes |

The ranges are calibration proposals, not established game rules. A low-confidence score near the middle is not a claim that the text proves average ability; it marks inadequate or mixed evidence pending review. Do not infer speed from flight on an external vehicle, wisdom from a title, strategy from victory alone, courage from power, or devotion from relationship alone.

## Evidence and uncertainty

For each score, record a brief episode-based rationale, source tradition, confidence, exact textual locator when verified, and status. Prefer repeated actions and narrative outcomes over other characters' praise. Distinguish direct demonstration from inference. Mark confidence High only for direct and repeated evidence, Medium for a clear but narrower episode or interpretive inference, and Low where evidence is sparse, mixed, or translation-sensitive. For Low evidence, the proposed number is provisional and may be replaced or left unscored if the eventual data format allows it; do not fill gaps with feats from another tradition.

Variants are not averaged. Record the textual edition and report disagreements as uncertainty. Never invent a chapter, sarga, or verse locator. Exact critical-edition alignment is not yet established for these proposals.

## Review process

1. Owner reviews the seven benchmark proposals in [the benchmark review](docs/ATTRIBUTE_SCORING_BENCHMARK.md) and the data-only file `docs/scoring/benchmark_proposals.json`.
2. Owner confirms source editions, calibration, rationales, confidence thresholds, and each value; update this document and preserve a review history.
3. Only after explicit approval, apply the method to the remaining 93 and keep every new proposal `OWNER_REVIEW_REQUIRED` until individually approved.
4. Only owner-approved values may be considered for production catalogue integration. UI and engine must consume data, not contain textual rationales or score-calculation logic.

## Current status

Seven draft benchmark records exist. Zero proposed scores have been approved or integrated. The other 93 have not been scored. No scoring automation, app integration, or score-validation tests were run in this task.
