# Game engine architecture

The `domain` package remains pure Kotlin and independent of Android/Compose/transport.

- `GameSession` is the authoritative immutable state snapshot. It contains selected `GameMode`, start/deadline monotonic milliseconds, player points/status, `pendingPot`, `excludedCards`, completion reason, winner/final standings, Rank snapshot/range, revision, and expected card identities.
- Card conservation checks exact identity and card data across every player deck, the pending pot, and excluded cards. Voluntary exit moves only the player's remaining deck into excluded cards; pot ownership is not changed.
- `GameEngine` owns preparation, Rank 1 first caller, active-player comparison, elimination, points, zero-card elimination, last-player completion, timed winner selection, and Rank tie-break rules.
- `HostCommandProcessor` synchronizes gameplay commands and timer ticks. Its injected monotonic clock establishes a single boundary: at `now >= deadline`, expiry is processed before a newly handled command. An earlier accepted command completes atomically first. Duplicate command IDs and stale revisions remain protected.
- The UI countdown is only presentation. The match deadline is stored in session state, starts when first-caller selection begins gameplay, and is not recreated when routes/screens change. The local preview keeps this state in memory; it has no process-death persistence or online server clock yet.
- `RankCatalogueValidator` checks 100 unique character IDs, 100 present positive integer ranks, uniqueness, and the supplied approved range of 1..100. It does not assign values. Current production catalogue has 100 null ranks.
- Points update in the same transition that records the completed round. Tie subrounds award none; final Clash winner gets one. Host idempotency prevents duplicate awards.

## Timer expiry
Highest active points wins. For an equal score, the engine checks the full Rank catalogue, confirms active card ranks match the session snapshot, then compares each active player's minimum Rank across their remaining deck. `pendingPot` and excluded cards are excluded from this calculation. If catalogue data/range is invalid, the session stops with `RANK_CATALOGUE_REQUIRED` and no winner.

## Elimination and pot boundary
Confirmed elimination records `PlayerStatus.ELIMINATED`, empties the player's current deck into `excludedCards`, preserves score/history, and leaves contributed pot cards untouched. A sole remaining active player wins automatically. If a Clash has fewer than two tied active participants while multiple players remain active, the engine preserves the pot and stops with `CLASH_PARTICIPANTS_EXHAUSTED`; no alternate pot rule is fabricated.

## Limits
The host processor is local and single-device; it does not authenticate peers or order remote packet arrival. The approved Rank range is 1..100 and a separate complete proposal set exists, but every production assignment remains unapproved and unset. Process recreation loses the in-memory session. “New Clash attribute” meaning remains open. See [rules](../gameplay/GAME_RULES.md) and [edge cases](../gameplay/EDGE_CASES.md).

## Points, modes, and standings
`GameMode` stores the selected 5/10/15/30 minute duration or Endless. `selectFirstCaller` starts the monotonic timer when gameplay begins. The synchronized processor arbitrates expiry against commands; timer expiry chooses highest points and breaks a score tie by each active player's minimum Rank across the entire remaining deck. It ignores pot/excluded cards. Rank ties cannot resolve in production until all 100 catalogue entries have approved unique ranks in 1..100. Each winning normal call and final Clash winner gets one point; intermediate ties do not.

`PlayerController` identifies HUMAN or AI; `AiDifficulty` is session-player metadata. `AiDecisionViewFactory` produces a redacted view containing the AI's own full remaining deck, public deck counts, and revealed round summaries. `AiPlayerAgent` receives only that view and returns a `HostAction`; UI orchestration submits the action through `HostCommandProcessor` with a stable command ID and current revision. AI has no separate engine, card movement, scoring, timer, Rank, or elimination implementation. AI decision code never receives opponent deck contents.

The UI countdown is presentation over the session deadline. Timer state is in-memory only and does not survive process death. Final standings and winner are engine state, not Compose calculations.
