# Debugging guide

## Build/setup issues
- **Android SDK location missing:** create local `local.properties` with `sdk.dir` using forward slashes, such as `sdk.dir=C:/Android/Sdk`. This file is git-ignored and machine-specific.
- **Platform/build-tools missing:** install `platforms;android-37` and `build-tools;36.0.0` with SDK Manager; accept licenses.
- **Wrong Java version:** set `JAVA_HOME` to JDK 17 and put its `bin` first on PATH. AGP 9.5.0 uses JDK 17.
- **Gradle distribution download fails:** check network/proxy access to the wrapper distribution URL and use the checked-in wrapper; do not substitute an arbitrary Gradle version.
- **AGP 9 complains about Kotlin Android plugin:** AGP 9 has built-in Kotlin. Do not reapply `org.jetbrains.kotlin.android`; keep the Compose compiler plugin as configured.
- **Compose pointer `consume` import fails:** the invalid standalone import was removed while `change.consume()` member calls were retained. Check current source and Compose API before changing gesture behavior.
- **Kotlin compile failure:** preserve the first compiler diagnostic and relevant file/line. Fix the direct issue only; do not downgrade plugin/dependency versions as a workaround.

## Device/app issues
- **ADB unauthorized/offline:** unlock phone, accept its USB-debugging prompt, reconnect cable, then run `adb devices -l` again.
- **Install fails:** confirm `assembleDebug` produced the expected APK and use the correct device serial. Check Android version against `minSdk 26`.
- **Artwork placeholder:** expected until a matching local asset is added under `app/src/main/assets/cards/`.
- **Join shows no rooms:** expected; network discovery and transport are unimplemented.
- **Game stops on exhaustion:** expected explicit rule-decision state. Preserve the pot and report it; do not infer a winner/elimination.
- **Settings reset:** expected; values are local composable state, not persisted.

For runtime evidence collect filtered `adb logcat`; for build issues attach full Gradle output. See [Troubleshooting](../project/TROUBLESHOOTING.md).
