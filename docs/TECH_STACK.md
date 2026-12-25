# Technology stack

## Configured application stack

| Component | Configured version/value | Use |
| --- | --- | --- |
| Android Gradle Plugin | 9.5.0 | Android app tasks and built-in Kotlin support |
| Gradle wrapper | 9.6.0 (`-bin`) | Reproducible Gradle launcher |
| Kotlin Android plugin | Not applied; AGP 9 built-in Kotlin is used | Compiles Kotlin in the Android module |
| Compose compiler Gradle plugin | 2.4.10 | Compose compiler integration |
| Compose libraries | BOM `2026.09.00`; Material 3, UI, tooling-preview/tooling use BOM-managed versions | UI toolkit and components |
| Activity Compose | 1.13.0 | `ComponentActivity.setContent` |
| Navigation Compose | 2.9.6 | In-app route graph |
| Lifecycle runtime Compose | 2.10.0 | Declared dependency; no ViewModel architecture is present |
| Compile SDK / target SDK | 37 / 37 | Android compile API and target behavior |
| Minimum SDK | 26 | Lowest declared Android API |
| Java source/target and Kotlin JVM target | 17 | Bytecode/toolchain target |
| Application ID / namespace | `com.epictrump.app` | Android package and generated app namespace |
| Unit-test library | JUnit 4.13.2 | Local JVM test source |

The Kotlin Android plugin is intentionally absent from root and app plugin blocks because AGP 9 supplies built-in Kotlin. The Compose compiler plugin remains applied. There is no `gradle/libs.versions.toml`; dependency declarations are in `app/build.gradle.kts`.

## Developer tools
Use JDK 17, Android SDK Platform 37, Android Build Tools 36.0.0, platform-tools/ADB, and the checked-in Gradle wrapper. The project contains a machine-local `local.properties` that points to an SDK directory and is git-ignored. Configure your own SDK path locally. The wrapper downloads the Gradle distribution on first use.

Compose UI-test and AndroidX instrumentation-test dependencies are configured for the authored exit-flow UI test, but no instrumentation test has been run. No lint, ktlint, detekt, Hilt, Room, DataStore, billing, or ad SDK is configured. JVM test sources exist; tests have not been run.

## Dependency inventory notes
`androidx.compose.material3:material3`, `androidx.compose.ui:ui`, `ui-tooling-preview`, and debug `ui-tooling` omit individual versions and are controlled by the declared Compose BOM. Do not invent resolved library versions from the BOM declaration alone. Other direct versions are shown above and in `app/build.gradle.kts`.

## Planned, not configured
Local Wi-Fi transport, persistence, dependency injection, billing, advertisements and Play distribution are future work. See the indexed networking and monetization design documents.

