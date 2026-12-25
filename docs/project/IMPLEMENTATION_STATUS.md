# Implementation Status

Updated: 2026-11-04. Source status is from inspection; current changes have not been built or tested.

## Implemented in source
- Pure Kotlin engine/processor, revision and command-ID checks, preparation lock validation, and identity conservation.
- Active-game Home/Back confirmation. Confirm sends an elimination command through `HostCommandProcessor`; cancel does not mutate state.
- Voluntary leave excludes the player's remaining deck in `excludedCards`; it preserves the Clash pot and all identities, marks the player eliminated, and prevents further commands by that player. A sole active survivor wins; three/four-player games otherwise continue.
- Zero-card players are marked eliminated after card resolution. A Clash with fewer than two eligible tied players and multiple active players stops with a preserved pot and `CLASH_PARTICIPANTS_EXHAUSTED`.
- Match modes: Quick 5m, Standard 10m, Extended 15m, Long 30m, Endless. Selection is stored on `GameSession`; the monotonic deadline starts after preparation at first-caller selection.
- Host processor serializes timer ticks with commands and resolves `now >= deadline` before a new command. Countdown and points/status scoreboard appear across gameplay, result and Clash screens.
- Each completed winning normal call awards one point; final Clash result awards one; intermediate ties/exit do not. Timer winner uses points, then lowest Rank among all remaining deck cards.
- Final result displays standings, points, best Rank if available, mode, and completion reason. Endless mode shows no countdown and ends by last active player.
- Generic Rank catalogue validation exists for the approved 1–100 range; no production Rank assignments are integrated. At timed expiry, a points tie with missing/invalid Rank data pauses at `RANK_CATALOGUE_REQUIRED` without inventing a winner.
- Game Type selection offers Single Player and Multiplayer. Single Player creates one human and 1–3 AI-controlled players, with Easy/Normal/Hard and all existing game modes. AI gets only its own deck attributes and public revealed history, chooses legal attribute/Clash actions, and submits revisioned commands through `HostCommandProcessor`; the engine remains the only rules implementation.
- Demo Rank is now stable by character ID and the Rank 1 character is always included in preview deals, so human/AI copies of the same character share the same preview Rank. These are synthetic preview values, not approved production assignments.
- The owner has specified the global Rank range 1–100 and authorized proposals for all 100 characters. The full story-based ranking dataset is separate from runtime catalogue values; all proposals are `OWNER_REVIEW_REQUIRED`. The original seven-character cohort order is preserved.

## Preview-only and limitations
- The app is a one-device preview, not network multiplayer. A leaving device returns Home; other players cannot receive remote updates. The single-device Home notice reports a two-player auto-win.
- The current production catalogue has 100 names, 100 missing Rank values, and an approved range of 1–100. A separate 100-entry proposal dataset covers ranks 1–100, but no proposed Rank is production-approved. Preview ranks are synthetic but stable by character identity and are not production catalogue assignments.
- AI decisions are local single-device preview behavior. There is no model service or network protocol; difficulty heuristics are deterministic. Multiplayer remains disconnected.
- If fewer than two tied active players remain during Clash while multiple players remain active, the pot is preserved and owner resolution is still needed.
- Existing rank tie-break examples/tests use synthetic test fixtures only; they do not establish a production range.
- No persistence means process-death/reboot timer recovery is not implemented; in-memory Compose navigation/screen recreation does not restart the deadline.

## Validation
The last recorded `assembleDebug` succeeded before this implementation phase. No build, test, app launch or emulator was run for the current changes, per instruction. Current source and test sources are unverified.
