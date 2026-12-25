# Android application architecture

## Entry and navigation
`MainActivity.onCreate` calls `setContent { EpicTrumpApp() }`. `EpicTrumpApp` applies `EpicTrumpTheme`, remembers a Navigation Compose controller and declares routes for Splash, Home, Create, Join, Waiting, Preparation, Gameplay, Result, Clash, Game Over, Collection, Character Details, How to Play and Settings.

The app-level composable owns the local preview `HostCommandProcessor`, the immutable render snapshot derived from `processor.snapshot()`, configuration values, command numbering and transient action feedback. There is no ViewModel, saved game repository or process-death recovery. `processorRefresh` is a Compose invalidation counter so a new snapshot is read after synchronous processor operations; it is not a second game state.

## Screen responsibilities
Screens in `ui/screens` draw the interface and invoke callbacks. `PrimaryScreens.kt` contains splash/home/setup/help/settings/recovery; `PreparationPreviewScreen.kt` owns its timer, order-number and drag presentation state; `GameplayScreens.kt` renders gameplay, result, Clash and Game Over; `CollectionScreens.kt` browses catalogue metadata. The parent navigation composable routes callbacks into engine/processor transitions.

## Data and artwork
`EpicTrumpCatalogue` is presentation metadata; `PreviewCardFactory` creates seeded demo players and temporary numeric values. `CharacterArtwork` asynchronously opens a named asset on an IO dispatcher and shows a visible fallback if loading fails. There are no packaged character artwork files in the inspected source tree.

## State and error handling
`GameSession` is the gameplay snapshot. Attribute calls and Clash commands carry its displayed revision into `HostCommandProcessor`. Rejections become user-facing feedback while remaining on the screen. Preparation locks use the engine and select Rank 1 through the engine; local lock UI is marked complete only on callback success. Domain lists/maps are immutable-by-convention Kotlin values, not a persisted database model.

`GameMode`, points, active/eliminated status, timer timestamps, excluded cards, completion reason and final standings are also session/engine data. Timer ticks and commands pass through the synchronized host processor. UI countdowns and score rows render snapshots; Compose does not determine winners or award points. A tied timed result currently cannot be completed from production catalogue data because all 100 Rank assignments are missing; the approved range is 1–100.

Single Player adds one HUMAN and 1–3 AI-controlled `Player` records to the same `GameSession`. The app orchestration creates `AiDecisionView` from a current snapshot; only the AI's own deck attributes and public history enter that view. The `AiPlayerAgent` returns existing `HostAction` values. Those actions carry the same revision/command-ID protections and pass through the same `HostCommandProcessor` and `GameEngine`. Multiplayer remains a disconnected preview; no networking was added.

The Join screen, waiting room, Settings toggles, and purchase label are presentation placeholders; none establish connections or durable settings. Do not describe them as complete features.
