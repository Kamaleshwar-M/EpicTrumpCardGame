# Project structure

```text
.
├── AGENTS.md                         agent instructions
├── README.md                         newcomer entry point
├── build.gradle.kts                  root plugin declarations
├── settings.gradle.kts               repositories and app module
├── gradle/wrapper/                   Gradle 9.6.0 wrapper config/JAR
├── app/build.gradle.kts              Android config and dependencies
├── app/src/main/AndroidManifest.xml  launcher activity and declared permissions
├── app/src/main/java/com/epictrump/app/
│   ├── MainActivity.kt               Compose entry activity
│   ├── data/                         catalogue and preview-card factory
│   ├── domain/                       configuration, models, engine, host processor
│   └── ui/                           theme, navigation, screens, artwork loader
├── app/src/test/java/com/epictrump/app/
│   ├── data/EpicTrumpCatalogueTest.kt
│   └── domain/GameEngineTest.kt
├── app/src/main/assets/cards/        expected artwork location; assets absent currently
└── docs/                             contributor, QA and topic guides
```

`local.properties` is developer-machine configuration and is ignored by Git. `build/`, `.gradle/`, generated APKs and manifests are build outputs, not source documentation. The current `.gitignore` only contains `local.properties`; check `git status` before staging so generated/unrelated files are not accidentally committed.

Important code: `domain/DeckConfiguration.kt` validates and deals and contains `PreparationOrder`; `domain/GameModels.kt` defines session/card/round records; `domain/GameEngine.kt` transitions rules; `domain/HostCommandProcessor.kt` serializes commands. `data/EpicTrumpCatalogue.kt` is the source list for 100 names. `ui/navigation/EpicTrumpApp.kt` wires routes and preview state.
