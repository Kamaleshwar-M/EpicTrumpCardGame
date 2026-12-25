# EPIC TRUMP

EPIC TRUMP is an Android card-game project inspired by characters from the Ramayana and Mahabharata. Each card has a rank and six configurable values. Players choose one value per round, collect cards by winning, and enter a tied-player-only Clash when the highest value is tied.

## Current project

**Implemented in source:** one Android app module, Compose navigation and screens, a pure Kotlin engine, deck configuration/dealing/order helpers, a synchronized host command processor, a 100-name catalogue, artwork fallback, and JUnit 4 test source.

**Presentation preview:** Game Type → Setup → Preparation → Gameplay runs on one device with deterministic synthetic data. Single Player supports one human against 1–3 AI opponents at Easy/Normal/Hard; AI actions use a redacted view and the existing host processor/engine. Multiplayer remains a disconnected preview. The AI does not see hidden human cards. The Join screen does not connect to a real host.

**Not implemented:** network multiplayer, authentication, persistence, approved production Rank assignments/stat values, actual character artwork, billing, ads, and release signing/distribution. Settings are temporary screen state. A complete 100-character story-based Rank proposal set is in [review](docs/global_ranking_proposals.md); every proposed value remains `OWNER_REVIEW_REQUIRED` and production catalogue values remain null.

## Technology and folders

Kotlin/Compose app, AGP 9.5.0 with built-in Kotlin, Gradle wrapper 9.6.0, Compose compiler plugin 2.4.10, JDK 17, compile/target SDK 37, minimum SDK 26. Application ID: `com.epictrump.app`. See [TECH_STACK](docs/TECH_STACK.md).

- `app/src/main/java/.../domain`: models, configuration, engine, host processor.
- `.../data`: catalogue and synthetic preview factory.
- `.../ui`: Compose screens, theme, navigation and artwork loader.
- `app/src/test`: JUnit 4 engine and catalogue tests.
- `docs/`: contributor, architecture, game, QA and setup guides.
- Root Markdown files: authoritative rules, engine, UI, catalogue, status, changelog and designs.

Read [AGENTS.md](AGENTS.md) before changing source. Browse [docs/README.md](docs/README.md) for all documentation.

## Setup and build

Install JDK 17, Android SDK Platform 37, Build Tools 36.0.0 and platform-tools/ADB; accept licenses. Android Studio is optional. Set your SDK path in ignored `local.properties`; do not commit that machine-specific file. See [developer setup](docs/DEVELOPER_SETUP.md) and [phone setup](docs/ANDROID_PHONE_SETUP.md).

From PowerShell at the project root, set the path to your JDK 17 and build:

```powershell
$env:JAVA_HOME = 'C:\Path\To\JDK-17'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
.\gradlew.bat assembleDebug
```

The wrapper may download Gradle on first use. The APK is `app\build\outputs\apk\debug\app-debug.apk`.

```powershell
adb devices -l
adb install -r '.\app\build\outputs\apk\debug\app-debug.apk'
adb shell monkey -p com.epictrump.app 1
```

The first command lists authorized devices; the second installs/replaces the package; the third launches the app. Use `adb -s <serial> ...` if multiple devices are connected. More commands are in [Build and Install](docs/BUILD_AND_INSTALL_GUIDE.md).

## Navigation and QA

Splash proceeds to Home. Home opens Create, Join, Collection, How to Play and Settings. Create reaches a labelled local preview room and a 45-second preparation flow. After lock, Rank 1 calls first. Gameplay, Result and Clash render engine state. Collection opens character details. Join and the waiting room are not connected multiplayer; Settings are not saved.

Use [manual testing guide](docs/MANUAL_TESTING_GUIDE.md) and [test scenarios](docs/TEST_SCENARIOS.md) for walkthroughs. Their expected behavior is source-inspected, not manually verified; record Actual/Status during QA.

## Validation status

`.\gradlew.bat assembleDebug` succeeded after AGP 9 built-in Kotlin cleanup and removal of invalid Compose `consume` imports. The debug APK was produced. Unit tests have not been run. No physical-device installation, launch, or runtime behavior is recorded. See [IMPLEMENTATION_STATUS](IMPLEMENTATION_STATUS.md).

## Troubleshooting

SDK errors: see [developer setup](docs/DEVELOPER_SETUP.md). ADB errors: see [phone setup](docs/ANDROID_PHONE_SETUP.md). Build errors: see [debugging guide](docs/DEBUGGING_GUIDE.md). Missing art and unset values are expected preview limitations; see [known limitations](docs/KNOWN_LIMITATIONS.md).

## Exit, artwork, and score review status
A confirmed leave excludes only the player's remaining deck; contributed Clash-pot cards remain in the pot. Zero-card players are eliminated, and the sole remaining active player wins. A Clash stalemate with fewer than two tied active participants and multiple active players still requires owner review. The catalogue maps all 100 characters, but actual art files integrated: 0; see [manifest](docs/ARTWORK_MANIFEST.md) and [prompt briefs](docs/CHARACTER_ARTWORK_PROMPTS.md). Production Rank values remain unassigned in the approved 1–100 range; the full story-ranking dataset is review-only, and timed score ties stop until approved assignments are integrated. Seven attribute score profiles are also `OWNER_REVIEW_REQUIRED`; remaining attribute scores await review. See [scoring methodology](ATTRIBUTE_SCORING_METHODOLOGY.md) and [Rank methodology](RANKING_METHODOLOGY.md).
