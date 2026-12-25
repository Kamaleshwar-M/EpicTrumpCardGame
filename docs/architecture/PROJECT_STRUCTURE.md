# Project structure

~~~text
.
├── AGENTS.md                         coding-agent instructions
├── README.md                         project overview and quick start
├── CHANGELOG.md                      dated project changes and validation notes
├── build.gradle.kts                  root plugin declarations
├── settings.gradle.kts               repositories and app module
├── gradle/wrapper/                   Gradle 9.6.0 wrapper configuration and JAR
├── app/
│   ├── build.gradle.kts              Android configuration and dependencies
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/epictrump/app/
│       │   │   ├── data/             catalogue and preview-data factory
│       │   │   ├── domain/           models, configuration, engine, AI, host processor
│       │   │   └── ui/               theme, navigation, Compose screens
│       │   └── assets/cards/         expected artwork location; assets are not integrated
│       ├── test/                     pure Kotlin/JUnit tests
│       └── androidTest/              Android UI test source
└── docs/
    ├── README.md                     documentation index
    ├── architecture/                 application and engine architecture
    ├── gameplay/                     rules, screens, and round flow
    ├── catalogue/                    character data, scoring, Rank, and artwork
    ├── development/                  setup, build, and QA guides
    └── project/                      status, requirements, roadmap, and proposals
~~~

local.properties is developer-machine configuration and must not be committed. The root .gitignore excludes it, Gradle/Kotlin state, and build directories. Generated APKs and build manifests are outputs, not source.

Important implementation files include domain/DeckConfiguration.kt for configuration, dealing, and preparation order; domain/GameModels.kt for session/card/round records; domain/GameEngine.kt for gameplay transitions; domain/HostCommandProcessor.kt for command serialization; domain/AiPlayerAgent.kt for the AI decision boundary; data/EpicTrumpCatalogue.kt for the agreed 100 names; and ui/navigation/EpicTrumpApp.kt for routes and preview session wiring.