# Story-based global Rank methodology

## Status and approval boundary

This is a proposed method. The owner has specified the global range **1–100**, with 1 highest and 100 lowest, and has authorized a complete 100-character proposal set after reviewing the benchmark gate. Every assignment in [the complete proposal dataset](docs/global_ranking_proposals.md) remains `OWNER_REVIEW_REQUIRED`; none is approved production data. The seven benchmark positions remain a comparison cohort whose relative order is preserved in the global proposal.

## Source boundary

- Ramayana characters: Valmiki's *Ramayana*.
- Mahabharata characters: Vyasa's *Mahabharata*.
- Record the specific Sanskrit recension/critical edition and translation used for each exact locator before final approval. Online English texts cited in the benchmark are episode-finding aids; their section numbering may not map directly to a critical edition.
- Do not import feats from later retellings or devotional traditions. Do not invent verse, sarga, or parva references. If a locator is uncertain, cite only a verified book/episode or leave the evidence item unresolved.

## Shared evaluation standard

Compare demonstrated evidence across both epics using the same dimensions:

1. Combat and physical ability.
2. Exceptional feats and accomplishments.
3. Strategy and leadership.
4. Wisdom and judgment.
5. Courage and resilience.
6. Special abilities and powers, only where directly demonstrated in the selected text.
7. Overall contribution and narrative impact.

This is a holistic ordinal judgment, not an arithmetic mean of the six gameplay attributes. Do not award Rank for fame, popularity, title, divine identity, moral approval, or victory alone. Separate what a character directly does from praise voiced by another character. Record uncertainty and alternative interpretations rather than filling evidence gaps with assumptions.

## Required catalogue validation

Before production integration, require exactly the agreed 100 character IDs, one integer Rank for each, all ranks in 1..100, and a one-to-one unique mapping. Preserve assignments by character ID across deals and player ownership. Any missing/duplicate value fails validation. Validation must not repair or reassign values. AI and human cards must use the same catalogue Rank; preview-only synthetic values must be clearly labeled and must not be treated as approvals.

## Review sequence

1. Review or revise the seven-character cohort and the complete set in [the benchmark](docs/RANKING_BENCHMARK.md), [readable global proposal table](docs/global_ranking_proposals.md), and [machine-readable proposal dataset](docs/global_ranking_proposals.json).
2. Confirm the English locator baseline or designate a Sanskrit recension/critical edition and translation for final source checks.
3. Review all 100 assignments and unresolved source-tradition cases; keep every assignment `OWNER_REVIEW_REQUIRED` until explicit approval.
4. Integrate only approved assignments; retain proposals and review history separately from production data.
