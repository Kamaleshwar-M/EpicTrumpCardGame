# Android architecture

One Android app module. `MainActivity` hosts Compose. `EpicTrumpApp` owns the Navigation Compose graph and wires local preview state and host commands. Screens render session snapshots and emit callbacks. Domain code is pure Kotlin; data code contains catalogue and synthetic preview inputs. There is no ViewModel, dependency injection, persistence, network adapter, or separate client state projection.

`HostCommandProcessor` owns the preview session; `GameEngine` validates and produces transitions. Preparation UI owns transient timer/order/gesture state and sends final order through engine validation. Result values and winners come from `RoundRecord`. Keep this source-of-truth boundary if adding presentation behavior.

`AndroidManifest.xml` declares Internet, network state, Wi-Fi, multicast and local-network permissions, but no networking code exists. Permissions are not evidence of connectivity. See [system](docs/SYSTEM_ARCHITECTURE.md), [application](docs/APPLICATION_ARCHITECTURE.md), and [engine](GAME_ENGINE_ARCHITECTURE.md) architecture pages.
