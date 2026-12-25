# Game rules

This reference records owner-approved gameplay rules and distinguishes implementation status from rule approval.

## Players and cards
- A match has 2–4 players.
- Game type is Single Player (one human and 1–3 AI players) or Multiplayer. Multiplayer currently remains a local preview; network play is not implemented.
- 2 players: 50–100 total cards, even totals only.
- 3 players: 75–99 total cards, multiples of 3 only.
- 4 players: exactly 100 cards.
- Initial card distribution is equal.
- Rank is separate from POWER, SPEED, WISDOM, STRATEGY, COURAGE and DEVOTION.

## Preparation and first caller
Preparation lasts 45 seconds and Ready cannot shorten it. Numbered cards sort first in ascending order; unnumbered cards retain their original relative order. The deck locks at expiry. Rank 1's holder makes the first call.

## Normal round and Clash
The active caller selects an attribute; compare top cards. The highest value wins and receives all played cards at the back, then calls next. A top-value tie places all played cards into the pending pot. Only tied players participate in repeated Clash. The first valid host-accepted claim chooses the next attribute. The final Clash winner receives the entire pot at the back and gets one point for the completed winning call. Intermediate ties award no points. Each completed winning normal call awards one point.

## Leaving and elimination
A confirmed voluntary exit eliminates the player. The engine moves only that player's remaining deck to `excludedCards`; those cards are removed from play and cannot re-enter the same match. Cards already in `pendingPot` remain there and are not excluded or transferred. The leaving player retains their score/history for reporting but becomes inactive and cannot call or win. An active player who reaches zero cards is eliminated. If one active player remains, they win automatically; the transition awards no point for elimination itself. In 2/3/4-player examples this means the sole remaining player wins in a two-player match and two/three players continue after one leaves from three/four.

If elimination during Clash leaves fewer than two active tied participants while other active players remain, the engine preserves the pot and enters `RULE_DECISION_REQUIRED` (`CLASH_PARTICIPANTS_EXHAUSTED`); it does not invent a pot winner. If the leaving player was the normal caller, the next active seat in the existing player order becomes caller. This deterministic continuation is implementation behavior.

## Modes, timer, and points
- Quick Match: 300 seconds.
- Standard Match: 600 seconds.
- Extended Match: 900 seconds.
- Long Match: 1,800 seconds.
- Endless Mode: no timer.

The selected mode is saved in the session. The monotonic host timer starts when preparation completes and Rank 1 is selected, not in setup/lobby/preparation. Time continues across rounds, Clash, and navigation. Endless Mode never expires. At the exact expiry boundary, the synchronized host processor resolves expiry before a newly processed command; a command accepted earlier completes atomically first. Each final winning round awards exactly one point; retries/duplicate commands cannot award again. Endless points are statistics only.

When time expires, highest points wins. If points tie, compare each active player's lowest numerical Rank across all of their remaining deck; lower Rank wins. Pot and excluded cards do not count. Eliminated players do not enter active standings. The timer does not itself award a point. The approved Rank range is 1–100, but the production catalogue has no Rank assignments yet, so tied points currently stop at `RULE_DECISION_REQUIRED` (`RANK_CATALOGUE_REQUIRED`) without assigning a winner. This is a data-configuration blocker.

Endless Mode ends by last active player. Points do not override that result.

## Completion and unresolved boundaries
An all-cards winner, last-active-player win, or timer result ends the match with an explicit completion reason. A pending pot is preserved if the match ends by elimination or timer expiry before that pot is awarded.

All 100 story-based Rank assignments now have review-only proposals; production assignments remain missing until approval. Owner review remains necessary for the proposed rankings and source baseline, the multi-player Clash stalemate, and whether a repeated Clash attribute must differ from the previous one. Timed ties remain unresolved until Rank assignments are approved and integrated.

See [edge cases](EDGE_CASES.md), [engine architecture](../architecture/GAME_ENGINE_ARCHITECTURE.md), and [Rank catalogue format](../catalogue/CARD_CATALOGUE_FORMAT.md).

## Global Rank requirements
The production catalogue must contain exactly 100 unique character IDs, each with one integer Rank; ranks must be globally unique in the approved 1–100 range. Rank remains separate from the six attributes and attached to the character, identically for human and AI ownership. Current source has 100 catalogue entries but every production Rank is null. The seven story-based benchmark positions are review-only cohort positions, not global Rank assignments. Timed point ties therefore stop without a winner until all approved Rank assignments are integrated.

## AI opponents
Single Player supports one human against one, two, or three AI opponents at any existing timed or Endless mode and Easy, Normal, or Hard difficulty. AI decisions use the AI player's own remaining cards and public match history only; opponents' unrevealed cards and future decks are excluded from the AI decision view. AI normal calls, Clash claims, and Clash calls are submitted through `HostCommandProcessor` and resolved by the same engine transitions as human actions. Difficulty changes attribute selection only; it does not change card, points, Rank, timer, tie, or elimination rules.
