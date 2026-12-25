# Developer setup on Windows

## Required tools
- JDK 17 (Android Gradle Plugin 9.5.0 requires JDK 17).
- Android SDK Platform 37 and Build Tools 36.0.0.
- Android SDK Command-line Tools and Platform Tools (ADB).
- Git for source synchronization. Android Studio is optional; no source change requires it.
- Internet access for first wrapper/dependency download.

The project wrapper pins Gradle 9.6.0. `local.properties` is ignored and machine-local. Do not commit it.

## Configure SDK and JDK
Set these PowerShell values to paths on your machine, then run from the project root:

```powershell
$Sdk = 'C:\Path\To\Android\Sdk'
$Jdk = 'C:\Path\To\JDK-17'
$env:JAVA_HOME = $Jdk
$env:Path = "$Jdk\bin;$Sdk\platform-tools;$env:Path"
"sdk.dir=$($Sdk -replace '\\','/')" | Set-Content -Encoding ASCII .\local.properties
& "$Jdk\bin\java.exe" -version
Test-Path "$Sdk\platforms\android-37"
Test-Path "$Sdk\build-tools\36.0.0"
Test-Path "$Sdk\platform-tools\adb.exe"
```

Replace both placeholder paths. `java -version` should report 17; the three checks should return `True`. If command-line tools exist, install missing packages and accept licenses:

```powershell
& "$Sdk\cmdline-tools\latest\bin\sdkmanager.bat" --sdk_root="$Sdk" 'platforms;android-37' 'build-tools;36.0.0' 'platform-tools'
& "$Sdk\cmdline-tools\latest\bin\sdkmanager.bat" --sdk_root="$Sdk" --licenses
```

## Confirm the wrapper and compile

```powershell
Test-Path .\gradlew.bat
Get-Content .\gradle\wrapper\gradle-wrapper.properties
.\gradlew.bat --version
.\gradlew.bat assembleDebug
```

The first wrapper invocation may download Gradle 9.6.0. Build output should include `BUILD SUCCESSFUL`; the APK path is documented in [Build and Install](BUILD_AND_INSTALL_GUIDE.md). The last recorded compile/package build succeeded on 2026-11-04. Unit tests and device behavior are not thereby validated.
