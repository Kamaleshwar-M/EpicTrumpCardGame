# Preparation rules

Preparation is exactly 45 seconds. Ready cannot end it early. The screen measures elapsed time from `SystemClock.elapsedRealtime`; after expiry it attempts the lock. In-progress submissions are guarded, and rejected lock or first-caller operations display an error with retry.

Tap a card to assign the next positive ordering number; tap it again to remove that assignment. `PreparationOrder.lock` validates unique IDs/numbers, outputs numbered cards ascending, then unnumbered cards in their current relative order. Only numbered cards may be dragged. A move refreshes numbers for the numbered cards in visible order while preserving unnumbered relative order. The screen disables reordering after expiry/lock.

The UI's ordered catalogue IDs map back to the exact dealt domain cards. `GameEngine.lockPreparation` checks player set, equal size, exact IDs and full original card equality, phase and no duplicate lock. `selectFirstCaller` then requires exactly one Rank 1 holder. This preview orders one local player's deck, not a real multi-device preparation.
