# Navigation flow

`EpicTrumpApp` starts at Splash; a short timer navigates to Home. The source graph includes Home → Create, Join, Collection, How to Play and Settings; Create → Waiting → Preparation → Gameplay → Result; Result → Gameplay, Clash or Game Over; and Collection → Character Details.

- Create disables invalid sizes. Its preview room is not a live room; “start” makes a seeded local engine session.
- Preparation can return to Waiting. On successful lock and caller selection, navigation replaces the preparation route with Gameplay.
- Accepted normal/Clash calls navigate to Result. Continue chooses Gameplay, Clash/rule-decision or Game Over from the latest processor snapshot.
- Rejected gameplay commands keep the current route and show feedback. Missing session/result cases show recovery actions.
- Game Over can start another preview through Create or return Home and clear the current preview processor.
- Join shows disconnected/manual-address presentation only; it has no connection transition. Collection detail, How to Play and Settings use back navigation.

Navigation state is not saved game state and does not establish multiplayer. See [screen specification](../UI_SCREEN_SPECIFICATION.md).

## Active-game exit request
Home and Android Back on active Gameplay, Clash, and Result open the same confirmation. Cancel is state-neutral. Confirm submits `RequestElimination` with the displayed revision through the authoritative processor. If accepted, the current session applies elimination and the local preview navigates Home; rejection retains the current screen. The engine preserves pot cards and excludes the departing player's remaining deck. There is no remote state propagation. A multi-player Clash stalemate remains on an explicit rule-decision state.
