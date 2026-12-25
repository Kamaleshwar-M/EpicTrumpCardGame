# Deck configuration

`DeckConfiguration.isValid` is the domain check used by Create Game and `DeckDistributor`.

| Players | Total cards allowed | Cards each |
| --- | --- | --- |
| 2 | 50–100 inclusive, even only | total divided by 2 (25–50) |
| 3 | 75–99 inclusive, divisible by 3 | total divided by 3 (25–33) |
| 4 | exactly 100 | 25 |

Other player counts/totals are invalid. `validSizes(playerCount)` supplies valid UI choices; `cardsPerPlayer` requires a valid configuration. The distributor requires enough cards and unique IDs, shuffles with the given Kotlin `Random`, takes the configured total, and assigns equal chunks. It does not mutate the source catalogue list.

The preview factory uses the supplied 100-name list and a fixed seed. The domain helper also allows a larger catalogue and selects the required subset. It does not persist a game. See the authoritative [rules](../GAME_RULES.md).
