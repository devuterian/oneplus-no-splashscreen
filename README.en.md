<div align="center">

# ≡ OnePlus No Splashscreen

### An LSPosed module that quiets startup screens in TMAP, NAVER Map, and Baemin

[한국어](README.md) | **English** | [日本語](README.ja.md)

</div>

This module shortens a few startup annoyances in specific apps: splash flows, fullscreen ad activities, and large startup images.

It does not fully remove every splash screen. Android can show the starting window before app code runs, so an LSPosed app hook cannot reliably prevent it from existing. This project focuses on hiding what appears after that point as quickly as possible.

## Features

- TMAP `com.skt.tmap.ku`: skips the startup flow in `TmapIntroActivity`.
- NAVER Map `com.nhn.android.nmap`: closes Google ad activities and hides large startup images and backgrounds.
- NAVER Map: keeps the normal launcher entry so it does not jump into the route screen.
- NAVER Map: keeps portrait lock when the app tries to enable auto-rotation again.
- Baemin analysis APK `com.sampleapp`: closes `StoryAdFullScreenActivity`.

## Compatibility

- Android 8.0 or newer
- LSPosed or a compatible Xposed environment
- Scoped apps:
  - `com.skt.tmap.ku`
  - `com.nhn.android.nmap`
  - `com.sampleapp`

**Note:** This module hooks internal app class names. If an app update changes those classes or methods, part of the module may stop working.

## Install

1. Build the APK.

```sh
./gradlew assembleDebug
```

2. Install it on the device.

```sh
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

3. Enable the `No Splash` module in LSPosed.
4. Select the three scoped apps listed above.
5. Reboot the device, or force-stop the target apps and open them again.

## Build

```sh
./gradlew assembleDebug
```

Output:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Small regression check:

```sh
./scripts/check.sh
```

## Troubleshooting

- If nothing changes, first check that the module is enabled in LSPosed.
- Check that the target app is selected in the module scope.
- Force-stop the app and open it again.
- If it still fails, check the Xposed log for `NoSplash:`.
- If real NAVER Map UI disappears, the startup-image heuristic is too broad. In that case, narrow it to exact resource IDs.

## Emergency Stop

If something breaks, disable this module in LSPosed and reboot. You can also uninstall the APK.

```sh
adb uninstall com.marierie.nosplash
```

## Notes

- This module does not modify ad servers or app data.
- It does not remove Android's starting window itself.
- Rooted/Xposed environments vary by device. Test on real hardware before relying on it.
- `apks/` and `analysis/` are local analysis files and are not included in the repository.

## License

No license file is included yet.
