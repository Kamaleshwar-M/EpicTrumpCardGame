# EPIC TRUMP

EPIC TRUMP is an Android card game inspired by the Ramayana and Mahabharata. Players choose one of six card attributes each round. The highest value wins the played cards; tied high values lead to a Clash among the tied players.

## Project status

The repository contains an Android app with a pure Kotlin game engine, Compose screens, a 100-character catalogue, deterministic preview data, AI opponents, and automated test source.

The current app is a **single-device preview**. Single Player supports one human against one, two, or three AI opponents. Multiplayer screens are not connected to a network host. Production character art, approved catalogue values and Ranks, persistence, authentication, online play, billing, and ads are not implemented.

See [implementation status](docs/project/IMPLEMENTATION_STATUS.md) for a precise feature and validation record. Preview values and proposed Ranks are not approved final game data.

## Quick start

Requirements: JDK 17, Android SDK Platform 37, Build Tools 36.0.0, and Android platform-tools. Android Studio is optional. Put the machine-specific SDK path in the ignored local.properties file. See [developer setup](docs/development/DEVELOPER_SETUP.md).

From the project root in PowerShell:

~~~powershell
$env:JAVA_HOME = 'C:\Path\To\JDK-17'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
.\gradlew.bat assembleDebug
~~~

The debug APK is written to app\build\outputs\apk\debug\app-debug.apk. For device installation and troubleshooting, use the [build and install guide](docs/development/BUILD_AND_INSTALL_GUIDE.md).

## Project layout

- app/src/main/java/com/epictrump/app/domain: game models, configuration, engine, AI boundary, and host command processor.
- app/src/main/java/com/epictrump/app/data: character catalogue and preview card data.
- app/src/main/java/com/epictrump/app/ui: Compose theme, navigation, and screens.
- app/src/test: pure Kotlin/JUnit tests.
- docs/: project documentation grouped by topic.

Read [AGENTS.md](AGENTS.md) before making code or documentation changes. Use the [documentation index](docs/README.md) to find topic guides.

## Documentation map

- [Gameplay rules and screens](docs/gameplay/GAME_RULES.md) · [UI specification](docs/gameplay/UI_SCREEN_SPECIFICATION.md)
- [Architecture and data flow](docs/architecture/PROJECT_STRUCTURE.md) · [engine architecture](docs/architecture/GAME_ENGINE_ARCHITECTURE.md)
- [Character catalogue and art status](docs/catalogue/CHARACTER_CATALOGUE.md) · [Rank proposals](docs/catalogue/global_ranking_proposals.md)
- [Development and testing](docs/development/DEVELOPER_SETUP.md) · [test strategy](docs/development/TEST_STRATEGY.md)
- [Implementation status and limitations](docs/project/IMPLEMENTATION_STATUS.md) · [roadmap](docs/project/ROADMAP.md)
- [Changelog](CHANGELOG.md)

## Current validation record

The last recorded debug build succeeded after the AGP 9 built-in Kotlin compatibility fix and Compose pointer import cleanup. Unit tests have not been run. No current physical-device installation or runtime result is recorded. See [implementation status](docs/project/IMPLEMENTATION_STATUS.md) and the dated [changelog](CHANGELOG.md) for evidence.