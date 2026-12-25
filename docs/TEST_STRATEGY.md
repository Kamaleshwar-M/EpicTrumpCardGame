# TEST_STRATEGY

## Exit / scoring / artwork follow-up coverage
Existing source now includes domain cases for 2–4-player exit pause, Clash-pot preservation, card conservation and command idempotency, plus Compose tests for visibility, confirmation/cancel, Back and active Result/Clash. These are authored only; none has been executed. Add tests before any approved final elimination rule for remaining-deck and pot disposition, 2/3/4-player outcomes, rejoin behavior, and departure by tied/non-tied players. Add data validation for exact 100 artwork mappings and the seven proposal records (six integer values in 1–100, separate rank, explicit status), but do not test or assert unapproved gameplay outcomes. Remaining 93 scoring cases must await benchmark approval.
