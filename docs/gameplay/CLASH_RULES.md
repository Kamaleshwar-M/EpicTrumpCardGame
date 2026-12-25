# Clash rules

A highest-value tie removes only the played cards from participating decks and appends them to `pendingPot`, preserving earlier pot cards. `clashParticipants` contains only active players tied at the maximum; lower-scoring players do not play the next Clash.

In `CLASH_WAITING`, only an active tied participant can claim. Synchronized `HostCommandProcessor.process` accepts one current-revision claim. The claimant chooses an attribute; only active tied players' next cards are compared. A repeated tie adds cards to the existing pot without awarding points. The final winner receives the entire accumulated pot at the back, becomes next caller, and receives exactly one point for the resolved winning call.

A confirmed leaver's **remaining deck** goes to `excludedCards`; cards already contributed to the pending pot remain there. A zero-card tied player is eliminated after the reveal, but their just-played card stays in the pot. If fewer than two tied players can continue and more than one player remains active overall, the engine stops in `RULE_DECISION_REQUIRED` / `CLASH_PARTICIPANTS_EXHAUSTED` while preserving the pot. The owner still needs to decide how that exceptional stalled pot should proceed.

The processor is local command arbitration only; the preview uses a fixed local actor and is not multiplayer. The rules say “new attribute,” but the engine still permits the preceding attribute; clarification remains open.
