# Build and release guide

## Debug build
Requires JDK 17, Android SDK Platform 37, Build Tools 36.0.0, accepted SDK licenses and local `local.properties`. The checked-in wrapper pins Gradle 9.6.0.

```powershell
$env:JAVA_HOME = 'C:\Path\To\JDK-17'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
.\gradlew.bat assembleDebug
```

From the project root this creates `app\build\outputs\apk\debug\app-debug.apk`. First use may download the Gradle distribution. Installation and logcat commands are in [Build and Install](docs/BUILD_AND_INSTALL_GUIDE.md). Last recorded debug build succeeded on 2026-11-04; this does not mean tests or runtime are validated.

## Tests and releases
Test source exists but no tests have been run. If authorized, run `.\gradlew.bat testDebugUnitTest` and report the actual output. Release signing, Play App Bundle, privacy review, approved card content/art, billing, ads and distribution are not configured. Do not distribute this preview as a finished game; see [Release Guide](docs/RELEASE_GUIDE.md).
