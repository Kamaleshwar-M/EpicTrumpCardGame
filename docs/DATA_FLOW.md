# Data flow

## Preview game creation and preparation
```mermaid
sequenceDiagram
  participant UI as Compose Navigation
  participant Data as PreviewCardFactory
  participant Deal as DeckDistributor
  participant Engine as GameEngine
  participant Host as HostCommandProcessor
  UI->>Data: createDemoPlayers(config, fixed seed)
  Data->>Deal: shuffle/select/deal demo card pool
  Deal-->>UI: equal player decks
  UI->>Host: create GameSession(PREPARATION)
  UI->>Engine: lockPreparation(ordered decks)
  Engine-->>UI: updated session or rejection
  UI->>Engine: selectFirstCaller(updated session)
  Engine-->>UI: NORMAL_CALL session or rejection
  UI->>Host: replace preview processor with started session
```

## Attribute command
```mermaid
sequenceDiagram
 participant Screen as Gameplay/Clash screen
 participant App as EpicTrumpApp
 participant Host as HostCommandProcessor
 participant Engine as GameEngine
 Screen->>App: action + displayed revision
 App->>Host: HostCommand(id, expectedRevision, playerId, action)
 Host->>Host: synchronized revision/id arbitration
 Host->>Engine: validated domain transition
 Engine-->>Host: updated state or rejection
 Host-->>App: receipt
 App->>Host: snapshot()
 App-->>Screen: render latest session / rejection feedback
```

A round reveal creates a `RoundRecord` containing participating cards, compared values, winner (or tie) and whether it was a Clash. The same engine transition awards one point only to a completed normal/final-Clash winner. Elimination moves a leaver’s remaining deck to `excludedCards`; contributed pot cards stay in `pendingPot`. Timer expiry and gameplay commands share the synchronized processor boundary. The result screen reads engine records/session standings; it does not compare values itself. Swiping changes only a local inspection index. No external transport, persistence or network snapshot flow is implemented.
