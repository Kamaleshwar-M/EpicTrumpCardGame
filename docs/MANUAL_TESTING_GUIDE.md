# Manual testing guide (beginner steps)

This guide uses the debug build on an Android phone. Expected behavior below is based on source inspection. No physical-device QA has been recorded; fill the result fields in [Test Scenarios](TEST_SCENARIOS.md).

## 1. What you are testing
EPIC TRUMP is a Ramayana/Mahabharata card-game preview. Its Create-to-game flow uses the Kotlin engine and host processor, but one device stands in for all players. Join does not connect. Ranks and values shown in a match are generated demo data, not final approved card content. Missing character art is expected.

## 2. What you need
- Windows PowerShell.
- JDK 17.
- Android SDK Platform 37 and Build Tools 36.0.0, plus platform-tools/ADB; SDK licenses accepted.
- A USB data cable and Android phone with Developer Options/USB debugging enabled.
- Debug APK built from this checkout.

Setup details: [Developer Setup](DEVELOPER_SETUP.md) and [Android Phone Setup](ANDROID_PHONE_SETUP.md).

## 3. Connect the phone and check ADB
1. Unlock the phone, enable USB debugging, connect the data cable, and accept the phone's RSA authorization prompt.
2. In PowerShell run `adb devices -l`.
3. Expected: one device row ending with `device`. `unauthorized` means accept the prompt; no row means check cable/driver/USB mode.
4. If multiple devices appear, note the serial and add `-s <serial>` to install/launch commands.

## 4. Build, install and launch
From the project directory set Java 17 and build:

```powershell
$env:JAVA_HOME = 'C:\Path\To\JDK-17'
$env:Path = "$env:JAVA_HOME\bin;C:\Android\Sdk\platform-tools;$env:Path"
.\gradlew.bat assembleDebug
```

Expected: `BUILD SUCCESSFUL` and `app\build\outputs\apk\debug\app-debug.apk` exists. The wrapper may download Gradle the first time. Then:

```powershell
adb install -r '.\app\build\outputs\apk\debug\app-debug.apk'
adb shell monkey -p com.epictrump.app 1
```

Expected: install success followed by the EPIC TRUMP launcher screen. These commands are instructions only; this documentation task did not run them.

## 5. Navigate the screens
1. Splash should proceed to Home.
2. Tap **Collection**. Search a name, switch All/Ramayana/Mahabharata, and open a character. Rank/value placeholders and artwork fallback are expected. Try an impossible search and verify the no-results message. Back returns to the list/Home.
3. From Home open **How to Play**; read the rules summary and return.
4. Open **Settings**. Change display name/toggles, leave and return. State is preview-only and need not persist. The Remove Ads button is not connected.
5. Open **Join a Game**. Verify it says disconnected and discovery is unavailable. Do not expect network results.

## 6. Configure and prepare a preview
1. Home → **Play Local Game** → select **Single Player** or **Multiplayer**. For Single Player, choose 1, 2, or 3 AI opponents and Easy/Normal/Hard. Then select a valid total (2: even 50–100; 3: multiple of 3 from 75–99; 4: 100) and Quick (5m), Standard (10m), Extended (15m), Long (30m), or Endless. Observe the selected setup summary. Multiplayer remains a preview and does not connect devices.
2. Continue to the Waiting Room. The open slots are visual placeholders, not other devices. Tap **Preview preparation screen**.
3. In Preparation, note the 45-second countdown. Tap cards to add/remove positive order numbers. Drag only numbered cards. Check numbered-first order and unnumbered relative order when the timer ends. **Ready must not skip time.**
4. Leave the deal order unchanged to follow the scripted preview. At expiry, lock should complete and the engine should select the Rank 1 holder. If the engine rejects, record the message; retry remains available. Do not infer an outcome from demo cards.

## 7. Try gameplay, ties and Clash
1. Gameplay labels demo data. The human sees their own deck. AI caller/status updates appear in the same player row; its attribute selection is shown on the result screen. Swipe the card left/right to inspect the human's own cards and verify only the current top card is eligible. Swiping should not play/reorder a card.
2. With the deal unchanged choose **POWER** to follow the current demo path. The result screen reveals cards in sequence then displays engine-record values and winner/tie. Animations are presentation only.
3. Continue. A tie should show the accumulated pending pot and only tied players as Clash participants. In this one-device preview a fixed actor represents the claimant; this is not a real race between devices. Follow the POWER path for repeated ties and eventual engine completion if it occurs.
4. Game Over shows only an engine-sourced winner and may also show a preserved pending-pot count if elimination or timer expiry ends the match before that pot is awarded. Exiting excludes only the remaining deck and leaves already played pot cards in the pot. Zero-card players are eliminated; a sole survivor wins. If a Clash has fewer than two tied active participants while multiple players remain active, preserve the pot and leave the result unresolved. A timed score tie cannot be finalized while production Rank assignments are missing; the approved range is 1–100.

Changing attribute or preparation order can alter the preview sequence. Source logic does not guarantee the same scripted states for every choice.

## 8. Reinstall, uninstall and logs

```powershell
adb install -r '.\app\build\outputs\apk\debug\app-debug.apk'
adb uninstall com.epictrump.app
adb logcat -c
adb logcat | Select-String 'com.epictrump.app|AndroidRuntime'
```

`install -r` replaces the installed package, `uninstall` removes it, and filtered logcat helps capture app/runtime messages. Add `-s <serial>` if needed. For bugs include device model, Android version, build/APK date, exact steps, expected/actual result, and relevant logs.
