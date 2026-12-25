# Android phone setup

## Enable USB debugging
1. On the phone, open Settings → About device and tap Build number repeatedly until Developer Options are enabled (menu names vary by Android vendor/version).
2. Open Developer Options and enable USB debugging.
3. Connect a USB data cable and unlock the phone. Choose file transfer if the phone asks for a USB mode.
4. Accept the prompt to authorize this computer. Do not accept authorization on a shared/untrusted computer.

## Verify ADB
In PowerShell:

```powershell
adb version
adb devices -l
```

The device row should end in `device`. `unauthorized` means the phone has not accepted this computer's prompt. If no device appears, check cable/data mode, USB debugging, platform-tools path, phone authorization and Windows OEM driver. Reconnect after changing settings. If more than one device is listed, use `adb -s <serial>` for each command.

## Install and launch
Use the debug APK path and commands in [Build and Install](BUILD_AND_INSTALL_GUIDE.md). Android may show install/USB confirmation prompts. This project has no phone pairing, network room, or host discovery flow yet; ADB connects the developer's computer to the phone, not game players to each other.
