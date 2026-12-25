# Edge cases and safe stops

- Invalid player/deck configuration, insufficient card pool, duplicate dealt IDs, or invalid/substituted locked cards are rejected.
- Card conservation validates identity/data across active player decks, `pendingPot`, and `excludedCards`. An excluded card cannot return to any deck in the same session.
- Rank catalogue validation requires 100 entries, unique character IDs, a non-null positive integer Rank per character, unique Rank values, and a supplied approved range. No range or assignments are currently present; no ranks are fabricated.
- A confirmed leave is accepted only for an active session member during normal play or Clash. Their remaining deck is excluded; already contributed pot cards stay in the pot. Duplicate/stale commands are handled by the processor.
- Zero-card players are eliminated after a completed reveal. If one active player remains, they win automatically. If no active player would remain, reject the transition rather than create a winner.
- If Clash is left with fewer than two eligible tied players but multiple active players remain, stop with `CLASH_PARTICIPANTS_EXHAUSTED` and preserve the pot for owner review.
- Stale revisions, wrong caller, non-tied claimant, eliminated claimant, invalid phase or missing attribute are rejected without applying gameplay effects.
- Timed match expiry is serialized with commands by the host processor. A command processed at or after the deadline cannot reveal cards or award points; earlier accepted commands finish first.
- A points tie at timer expiry requires valid global Rank data. Missing range/ranks, duplicates, or card/snapshot mismatch stops with `RANK_CATALOGUE_REQUIRED` and no winner.
- Timer expiry leaves any pending pot intact; rank evaluation considers only remaining decks of active players, not pot/excluded cards.
- Missing UI session/result recovery, empty collection results, and missing image fallback remain.

No network transport, persistence, or remote host authority is implemented. “New attribute” semantics for Clash remain an owner clarification.
