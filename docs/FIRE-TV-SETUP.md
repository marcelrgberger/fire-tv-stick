# From a stock Fire TV Stick to a custom start screen

Use an Android-based Fire TV running Fire OS with API level 28 or higher. These instructions assume a stick you own, a computer on the same trusted network and a remote. The public package here is `za.co.digitalfreedom.tvhome`. If you changed the application ID, substitute yours everywhere. [Vega OS has a different developer workflow](https://developer.amazon.com/docs/vega/latest/developer-mode) and cannot run this Android project as written.

| When | What opens TV Home | What to check |
| --- | --- | --- |
| First install | Start the activity once | The full picture appears |
| Cold boot | Boot receiver, **Show at startup** on | The picture appears without opening the app by hand |
| Home button | Enabled service plus **Home button → TV Home** | From another app, Home returns to the picture |
| Idle | Fire OS starts the selected dream service | Only the picture appears |
| Wake | Fire OS dismisses the dream | The previous screen can resume |

Power on the TV and reboot the stick are different events. A stick powered from a wall outlet may stay running when the TV turns off. Waking it does not send a boot broadcast. Fire OS can display a boot logo, a system message or Amazon Home during transitions. No app can guarantee the first visible frame on every firmware.

## 1. Enable Developer Options on the TV

1. Plug the stick into the TV, power it and use the Fire TV remote. Finish normal device setup first.
2. Open **Settings → My Fire TV → About**. Some models call the first menu **Device & Software**.
3. Highlight the first row showing your device name. If Developer Options is hidden, press the center **Select** button seven times in quick succession. Look for the developer notification. Press **Back** once.
4. Open **Developer Options → ADB Debugging** and turn it on. If your version also requests permission to install from unknown sources, allow only what is needed for this installation. Restore any changed permission afterward.
5. Under **My Fire TV → About → Network**, note the private IPv4 address. Keep this screen and the address out of public recordings.
6. Connect the computer to the same trusted local network. Do not expose port 5555 to the internet. Follow [Amazon's Fire TV connection instructions](https://developer.amazon.com/docs/fire-tv/connecting-adb-to-device) if the menu names differ.

## 2. Connect one specific stick

Install [Android SDK Platform Tools](https://developer.android.com/tools/releases/platform-tools). On macOS or Linux, open a terminal in the project folder. Use the same terminal for the following commands. When prompted, enter the address without a port.

```sh
adb version
printf 'Fire TV IP address? '
read -r TV_IP
export ANDROID_SERIAL="${TV_IP:?Enter the device address}:5555"
adb connect "$ANDROID_SERIAL"
adb devices -l
```

Check the authorization prompt on the **television**. It may say USB debugging even over Wi-Fi. Approve only the connection from your computer. Reconnect once if needed. The device must be listed as `device`. Stop on `unauthorized`, `offline` or an unexpected model.

```sh
adb -s "$ANDROID_SERIAL" get-state
adb -s "$ANDROID_SERIAL" shell getprop ro.product.model
adb -s "$ANDROID_SERIAL" shell getprop ro.build.version.sdk
```

On Windows use PowerShell in a folder where the tools are on PATH. Set the target in that shell before using the single-line commands below.

```powershell
$TV_IP = Read-Host "Fire TV IP address"
$ANDROID_SERIAL = "${TV_IP}:5555"
adb connect "$ANDROID_SERIAL"
adb devices -l
adb -s "$ANDROID_SERIAL" shell getprop ro.build.version.sdk
```

## 3. Mirror the TV over Wi-Fi with scrcpy

The stick stays connected to the TV. The computer receives the screen over the authorized ADB connection. HDMI capture hardware is unnecessary for this workflow.

- **macOS**. Install with `brew install scrcpy`. If adb is missing, use `brew install --cask android-platform-tools`. See the [macOS guide](https://github.com/Genymobile/scrcpy/blob/master/doc/macos.md).
- **Windows**. Run `winget install --exact Genymobile.scrcpy` or use the [official Windows package](https://github.com/Genymobile/scrcpy/blob/master/doc/windows.md).
- **Linux**. Follow the [distribution and binary instructions](https://github.com/Genymobile/scrcpy/blob/master/doc/linux.md).

Start a view-only window and continue to use the physical remote. This command works with scrcpy 5.1. The audio stays on the TV.

```sh
scrcpy --serial="$ANDROID_SERIAL" --no-audio --no-control --max-size=1920 --max-fps=30 --window-title="Fire TV"
```

Close the window to end mirroring. For a live mirror while running other commands, open a second shell and set the same target there. Only one ADB connection is needed. If the picture lags, try `--max-size=1280 --max-fps=24 --video-bit-rate=4M`.

### Optional video capture

To [record the interface](https://github.com/Genymobile/scrcpy/blob/master/doc/recording.md) and mirror it at the same time, run this alternative from the repository root in a POSIX shell. Pick a fresh filename for each take. Stop with Ctrl+C. The `out/` directory is ignored by Git.

```sh
mkdir -p out
scrcpy --serial="$ANDROID_SERIAL" --no-audio --no-control --max-size=1920 --max-fps=30 --record="out/tv-home-$(date +%Y%m%d-%H%M%S).mp4"
```

Record only the interface and artwork you intend to share. Review every take for names, account pages, network details and private pictures. Streaming apps can blank protected video. Use the app menus for the demo and leave protected playback out of the recording.

## 4. Install and configure startup

First [choose a personal background](../README.md#use-your-own-artwork), then [build and install](../README.md#build-and-install) using the already authorized target. If you have connected the device, skip the repeated connection commands. Launch TV Home once. Open **☰ → Settings**. Set **Show at startup** to **On**. Set **Home button** to **Amazon** until you have tested opening and closing the app.

On the stock Fire TV home screen, turn off both autoplay settings under **Settings → Preferences → Featured Content** if you want silent previews. Save the original positions of those switches. This change only affects the stock preview area.

Before changing system integrations, save the original settings **once**. Run the following in a POSIX shell in the repository root. Keep the file locally for this device. A repeat run will refuse to replace the first copy.

```sh
(
  set -eu
  umask 077
  mkdir -p .local
  set -C
  {
    for key in enabled_accessibility_services accessibility_enabled screensaver_components screensaver_enabled screensaver_activate_on_sleep sleep_timeout
    do
      value=$(adb -s "${ANDROID_SERIAL:?Connect the intended stick first}" shell settings get secure "$key")
      printf '%s=%s\n' "$key" "$value"
    done
    value=$(adb -s "$ANDROID_SERIAL" shell settings get system screen_off_timeout)
    printf 'screen_off_timeout=%s\n' "$value"
  } > .local/fire-tv-before.txt
)
```

Check that all seven entries are present and readable. This record contains only the listed settings. If the initial read failed, keep any partial record separate and resolve the connection before making changes.

1. Follow [Optional Home button](../README.md#optional-home-button). Prefer the system picker. The ADB example is only for the documented empty-service baseline. Keep existing accessibility tools intact. Enable the TV Home switch in the app as well.
2. Follow [Optional screensaver](../README.md#optional-screensaver). If needed, choose an idle delay in the system screensaver menu. Preserve the existing sleep timer. The screensaver can only appear if Fire OS starts it before sleep.
3. Use **Back** to return to the picture. From a different app, press the physical **Home** button. Confirm the transition finishes on your artwork. Press **Select**, then **☰** and check the menu responds.
4. Leave the device idle. Confirm the screensaver shows only the selected wallpaper. Wake with a remote key. If the stick went to sleep first, review the system timers.
5. When no one is watching and the owner agrees, use **Settings → My Fire TV → Restart**. ADB and scrcpy will disconnect. Wait for startup, reconnect if needed and check the result **before** launching anything manually. The IP can change after restart.

```sh
adb -s "$ANDROID_SERIAL" shell getprop sys.boot_completed
adb -s "$ANDROID_SERIAL" shell dumpsys window windows | grep mCurrentFocus
adb -s "$ANDROID_SERIAL" shell dumpsys dreams | grep mCurrentDreamName
```

On Fire OS 7 the boot flag should reach `1`. Look for `WelcomeActivity` when the picture is foreground and `ArtworkDreamService` during the screensaver. The dream name can be empty while awake. Other versions may label these fields differently. A selected service alone does not prove that it ran.

## 5. Copy this device setup prompt

Use a local terminal session in the project directory. This works as a task description for Codex, Claude Code or Grok CLI with local shell access. Use an existing authorized session. The TV owner handles the on-screen authorization. Keep the image on the computer and pass the local path, never a public upload.

```text
Configure my own Android-based Fire TV Stick using this checkout. Read
README.md and docs/FIRE-TV-SETUP.md first. Use the existing source. Do not
change the firmware, root the device, disable the stock launcher or publish
any files. Do not use any paid API or upload my image.

Ask for my local wallpaper path and the exact device address if missing.
If Developer Options are hidden, guide me through My Fire TV, About, the
device name and seven Select presses. Wait for me to enable ADB debugging
and authorize my own computer on the TV. Use only that target with adb -s.
Check the model, Android SDK level and device state. Stop on an unexpected
target, unsupported system, missing permission or signature conflict.

Verify that Git ignores the local artwork before copying it into the debug
resource overlay. Use the correct extension and keep the original file safe.
Build the app, run the focused tests and check the package and signature.
If an earlier TV Home installation uses a different application ID, tell me
before installing a second copy. Never uninstall an app to fix a conflict.

Offer a view-only scrcpy mirror over this same authorized connection, with
no audio or control. Do not record unless I explicitly ask. Save the original
system settings locally before making changes. Never overwrite this record
or replace another accessibility service. Explain what each optional service
does and confirm the choices with me before enabling them.

Install with adb install -r targeting only my device and launch once.
Set Show at startup to On. Walk me through turning both featured-content
autoplay options off. Enable the optional Home service using the system
picker or the documented empty-list case, then switch Home button to TV Home.
Select the artwork dream service only after checking that it is available.
Use the same wallpaper for all three surfaces. Preserve sleep and idle timers.
If the firmware refuses a setting, leave it unchanged and tell me what failed.

Verify the picture, Select, the Menu key, long-press reorder and cancellation,
both two-row browsers, Home from another app and the idle picture. Confirm
before restarting. After a real restart, check the foreground before manually
opening TV Home. Distinguish cold boot from wake. Report pass, fail or untested
for each behavior and give the exact rollback steps for my saved baseline.
Keep my addresses, pictures, logs, APKs and settings private. Disconnect ADB
and advise me to turn off debugging after I finish the mirror and tests.
```

## 6. Disconnect or roll back

Close scrcpy and use `adb disconnect "$ANDROID_SERIAL"`. Turn off ADB debugging when you finish. The installed app runs on the stick without the computer. Mirroring requires the connection. For rollback, [restore the original settings before uninstalling](../README.md#restore-the-original-experience). Check the saved baseline, including any previous screensaver, and never write the literal word `null` as a component name.

| Symptom | Next check |
| --- | --- |
| No authorization prompt | Check the TV's current address, ADB debugging, shared network and client isolation |
| Multiple devices | Use [scrcpy's serial option](https://github.com/Genymobile/scrcpy/blob/master/doc/connection.md) and target the same address as adb |
| Home opens Amazon | Verify the accessibility service and the separate app switch. Check whether the installed launcher is supported |
| The app opens manually but misses boot | Open it once, inspect the startup switch and test a real restart. Firmware can block background launches |
| Menu or covers appear blank | Check the network and provider availability. The shelf works without a catalog |
| An update fails due to signing | Use the original signing key. An uninstall would erase local preferences |
