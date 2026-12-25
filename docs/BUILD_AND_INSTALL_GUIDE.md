# Build and install guide (PowerShell)

Run commands from the project root. Replace paths with your machine's JDK and SDK locations.

## 1. Check Java, SDK and wrapper

```powershell
$Sdk = 'C:\Path\To\Android\Sdk'
$Jdk = 'C:\Path\To\JDK-17'
$env:JAVA_HOME = $Jdk
$env:Path = "$Jdk\bin;$Sdk\platform-tools;$env:Path"
& "$Jdk\bin\java.exe" -version
Test-Path "$Sdk\platforms\android-37"
Test-Path "$Sdk\build-tools\36.0.0"
& "$Sdk\platform-tools\adb.exe" version
Test-Path .\gradlew.bat
Get-Content .\gradle\wrapper\gradle-wrapper.properties
```

Use JDK 17; SDK checks should be `True`; wrapper properties should name Gradle 9.6.0. If SDK packages are missing, see [Developer Setup](DEVELOPER_SETUP.md). Configure ignored `local.properties` with your own `sdk.dir`.

## 2. Check the connected phone

```powershell
& "$Sdk\platform-tools\adb.exe" devices -l
```

The status should be `device`, not `unauthorized` or `offline`. Phone setup steps are in [Android Phone Setup](ANDROID_PHONE_SETUP.md).

## 3. Build the debug APK

```powershell
.\gradlew.bat assembleDebug
```

Expected output ends with `BUILD SUCCESSFUL`. The APK is `app\build\outputs\apk\debug\app-debug.apk`. This command does not run unit tests or launch the app.

## 4. Install, launch and reinstall

```powershell
& "$Sdk\platform-tools\adb.exe" install -r '.\app\build\outputs\apk\debug\app-debug.apk'
& "$Sdk\platform-tools\adb.exe" shell monkey -p com.epictrump.app 1
```

`install -r` installs or replaces the package. The `monkey` command starts its launcher activity. Add `-s <serial>` after `adb` if multiple devices are attached. Reinstall after rebuilding by repeating `install -r`.

## 5. Uninstall and inspect logs

```powershell
& "$Sdk\platform-tools\adb.exe" uninstall com.epictrump.app
& "$Sdk\platform-tools\adb.exe" logcat -c
& "$Sdk\platform-tools\adb.exe" logcat | Select-String 'com.epictrump.app|AndroidRuntime'
```

Uninstall removes the package and local app data. `logcat -c` clears previous device logs; the final command streams matching messages until stopped with Ctrl+C. Capture the complete relevant failure and environment in a bug report.

Build status: `assembleDebug` succeeded 2026-11-04. Unit tests, install, and runtime are not validated by that record.
