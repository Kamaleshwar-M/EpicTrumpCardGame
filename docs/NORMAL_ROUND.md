# Normal round

A normal call is accepted only in `NORMAL_CALL` from the active `callerId`. The attribute must be nonblank and present on each active player's top card. Compare active players only. A highest-value tie moves the played cards into `pendingPot`; it awards no points. A completed winner receives the played cards and any pot at the back, becomes next caller, and receives exactly one point in the same state transition.

After card movement, any active player with zero cards is marked eliminated. Their played card remains with the winner or in the pending pot; no card is added to `excludedCards` unless the player voluntarily leaves with cards still in their deck. If one active player remains, they win automatically. Compose renders the `RoundRecord`, score, and engine session; it does not calculate a winner or award points.

Duplicate commands are blocked by the host processor's command ID/revision boundary. Swiping deeper cards remains inspection only. See [Clash](CLASH_RULES.md) and [edge cases](EDGE_CASES.md).
