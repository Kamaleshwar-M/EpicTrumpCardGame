# System architecture

The repository has one Android app module. The current application can be read as three code areas: Compose presentation/navigation, catalogue/preview data, and a pure Kotlin domain engine. There is no backend or transport layer.

```mermaid
flowchart TD
  A[MainActivity] --> B[EpicTrumpApp / Compose NavHost]
  B --> C[Compose screens]
  B --> D[HostCommandProcessor]
  D --> E[GameEngine]
  E --> F[GameSession and immutable domain records]
  C --> G[EpicTrumpCatalogue]
  B --> H[PreviewCardFactory]
  H --> I[DeckDistributor]
  I --> D
  C --> J[CharacterArtwork / local assets with fallback]
```

`HostCommandProcessor` is the authoritative mutable session holder in the preview; `snapshot()` supplies UI render state. `GameEngine` validates and creates transitions, while `GameSession` checks card identity conservation. Compose does not own gameplay outcomes. Its local state is limited to navigation, form/gesture/timer presentation state and command feedback.

The catalogue stores 100 names, epic group, generated IDs and expected asset paths, with rank/attribute values unset. `PreviewCardFactory` adds deterministic temporary cards for demonstration. No database, file persistence, client snapshot projection, host socket or discovery service exists.

See [application architecture](APPLICATION_ARCHITECTURE.md), [engine architecture](../GAME_ENGINE_ARCHITECTURE.md) and [data flow](DATA_FLOW.md). This diagram is based on source inspection; it is not a runtime trace.
