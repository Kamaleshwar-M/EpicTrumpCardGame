# Game flow

Rule details and owner decisions live in the root [GAME_RULES](../GAME_RULES.md). This chart describes the engine and presentation flow.

```mermaid
flowchart TD
 A[Choose legal player count and deck total] --> B[Create deterministic synthetic preview cards]
 B --> C[Preparation: 45 seconds]
 C --> D[Lock exact dealt cards in numbered-first order]
 D --> E[Select unique Rank 1 holder]
 E --> F[Caller selects attribute]
 F --> G{Highest tied?}
 G -- No --> H[Winner receives played cards at deck back and calls next]
 H --> I{One player owns all cards?}
 I -- Yes --> J[Game Over]
 I -- No --> F
 G -- Yes --> K[Played cards join pending pot]
 K --> L[Only tied players may claim Clash]
 L --> M[Accepted claimant selects attribute]
 M --> N{Highest tied again?}
 N -- Yes --> K
 N -- No --> O[Winner receives complete pot and calls next]
 O --> I
```

After each reveal, a zero-card player is eliminated. If one active player remains, that player wins. The exception is a Clash where fewer than two tied participants remain while multiple players remain active: it pauses in `RULE_DECISION_REQUIRED` with the pot intact. Create → Waiting → Preparation opens the local preview; Join is not connected and the waiting room does not represent real peers.

## Request to leave an active match
On Gameplay, Clash, or an active Result screen, Home/Back opens an exit confirmation. Cancel leaves game state untouched. Confirm submits one revisioned command to the host processor. On acceptance, the engine moves the leaving player's remaining deck to `excludedCards`; contributed pot cards remain in `pendingPot`. The player becomes eliminated. One remaining active player wins automatically; otherwise active players continue. If a Clash has fewer than two tied active participants while multiple players remain active, gameplay pauses with `CLASH_PARTICIPANTS_EXHAUSTED` and the pot preserved.
