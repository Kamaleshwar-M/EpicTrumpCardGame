# UI screen specification

Describes current source, not device-tested behavior. Navigation is wired in `ui/navigation/EpicTrumpApp.kt`.

- Splash automatically proceeds to Home. Home routes to Create, Join, Collection, How to Play and Settings.
- Home opens the Game Type screen with Single Player and Multiplayer. Single Player setup supports 1 human plus 1–3 AI opponents, Easy/Normal/Hard, and all five match modes. Multiplayer setup remains a disconnected preview.
- Create uses `DeckConfiguration.validSizes`; Continue opens the local preview Waiting Room. Join has manual-address entry and disabled discovery, but does not connect.
- Waiting Room displays either preview AI opponents with chosen difficulty or multiplayer preview slots; it does not wait for remote players.
- Preparation uses the 45-second monotonic timer and `PreparationOrder`. Tap assigns/removes an order number; only numbered cards may be dragged; Ready cannot shorten the timer. Lock and first-caller failures show retry feedback.
- Gameplay reads the host processor snapshot. It shows the human's own deck, allows read-only horizontal inspection, and enables a call only for the current caller's top card. AI actions appear as caller/status/result updates. Six configurable labels come from the catalogue. Rejected commands show feedback on the same screen.
- Result stages card reveals then values from `RoundRecord`; the displayed winner/tie comes from the record. Clash displays tied players, pot and accepted claim. Game Over displays the engine winner and any still-pending pot count; elimination or timer expiry may end a match while preserving a pot, as specified by the rules.
- Collection, detail, How to Play, Settings and recovery surfaces exist. Collection filtering has a no-results message; artwork loading falls back visibly.

The flow is a single-device presentation preview with seeded synthetic attribute values. AI uses a redacted decision view with its own deck and public match facts; Multiplayer is not connected. Other attribute choices or a changed preparation order can alter the demonstration. No networking, persistence, production art, billing or ads are implemented. `assembleDebug` succeeded on 2026-11-04; no UI/device test or runtime observation is recorded.

Character art uses the shared `CharacterArtwork` loader, but each screen supplies different geometry: flexible remaining space in gameplay/details, adaptive-grid widths with 142 dp preparation and 156 dp collection image heights, 54 × 68 dp result thumbnails, and a full-width 250 dp Game Over image. All loaded art uses `ContentScale.Crop`; no explicit orientation-specific breakpoints are present. Clash has no character image. Exact details and crop risks are in [the artwork sizing audit](../catalogue/ARTWORK_GUIDELINES.md#source-sizing-and-reuse-audit).

## Active-game exit
Gameplay, Clash and Round Result show a Home control where a player may request exit; Android Back opens the same confirmation. Cancel only closes the dialog. Confirm sends a revisioned `RequestElimination` command through `HostCommandProcessor` and navigates Home only when accepted. Accepted exit excludes that player's remaining deck, preserves cards already in the pot, and removes the player from active play. If one active player remains, Game Over shows that winner. If a Clash becomes stalled with multiple active players, the screen shows the unresolved rule state and preserves the pot. Rejected commands keep the current route and show feedback. The local one-device preview cannot update remote players.
