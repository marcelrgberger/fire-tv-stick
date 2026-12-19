# I hacked my Fire TV Stick

**TV Home** is a small Android app that turns a Fire TV into a quiet, remote-controlled home screen. Start with a full-screen illustration. Press **Select** for a six-app shelf or **☰** for a glass side menu with movies, shows, search and settings.

The "hack" is a sideloaded app. Fire OS, the Amazon launcher and all streaming apps stay installed. You can try the interface before enabling either of the optional system integrations.

## Screenshots

[![TV Home showing the app shelf over the included mountain landscape](docs/previews/home.png)](docs/previews/home.png)

| Full-screen artwork | Glass side menu |
| --- | --- |
| [![Neutral artwork with the controls hidden](docs/previews/artwork.png)](docs/previews/artwork.png) | [![Side panel with eight remote actions](docs/previews/controls.png)](docs/previews/controls.png) |
| **New movies** | **New TV shows** |
| [![Two rows of movie covers](docs/previews/movies.png)](docs/previews/movies.png) | [![Two rows of series covers](docs/previews/shows.png)](docs/previews/shows.png) |

Find the same movie on different services in [the search example](docs/FEATURES.md#search-continue-watching-and-recent-apps).

These are full HD captures of TV Home 1.3.3 on Fire OS 7 with the included wallpaper. Open a picture for the full-size view. App icons, the clock and provider listings vary by device and region. Cover art is loaded at runtime. The screenshots are examples of the interface.

**[Explore every feature and remote shortcut](docs/FEATURES.md)** · [Use your own picture](#use-your-own-artwork) · [Mirror the screen](docs/FIRE-TV-SETUP.md#3-mirror-the-tv-over-wi-fi-with-scrcpy)

## Follow the build

| I want to… | Start here |
| --- | --- |
| Recreate every feature from scratch | [Copy the complete build prompt](docs/BUILD-PROMPT.md) |
| Understand the code step by step | [Walk through the implementation and diagrams](docs/HOW-IT-WORKS.md) |
| Use my own wallpaper | [Add a private background](#use-your-own-artwork) |
| Prepare the stick | [Enable Developer Options and connect over Wi-Fi](docs/FIRE-TV-SETUP.md#1-enable-developer-options-on-the-tv) |
| Show the TV on my computer | [Mirror or record the interface with scrcpy](docs/FIRE-TV-SETUP.md#3-mirror-the-tv-over-wi-fi-with-scrcpy) |
| Set up automatic startup | [Copy the device setup prompt](docs/FIRE-TV-SETUP.md#5-copy-this-device-setup-prompt) |

To use the existing code, download the source or clone this repository. Open its root folder, choose your own picture and follow the device guide. The two prompts are independent. You can skip the build prompt entirely when using this checkout.

## What you can do

| From | Remote | Result |
| --- | --- | --- |
| Artwork | Select or any arrow | Reveal the app shelf, date and time |
| Shelf | Down | Expand into the app grid |
| App or folder | Hold Select | Move the tile with the arrows. Select saves, Back cancels |
| Moving an app | ☰ | Cancel the move and open folder and visibility options |
| Artwork or shelf | ☰ | Open the side menu |
| New movies or New TV shows | Left / Right | Browse covers. Cross an outer edge to change pages |
| Cover browser | Up / Down | Switch between the two rows |
| Cover browser | Select / ☰ | Open the title in its app or refresh the catalog |
| Apps and folders | Hidden apps | Restore an app to the grid |
| Shelf | Back | Return to the picture |

The shelf disappears after a minute of inactivity. The settings tile stays at the end of the grid. **Recent apps** shows up to six apps opened here. **Sleep settings** opens the Fire TV device panel where you can select Sleep if available.

```mermaid
flowchart LR
    Boot[Boot completed] -->|Startup enabled| Art[Artwork]
    Home[Amazon Home] -->|Optional Home service| Art
    Art -->|Select| Shelf[Six app tiles]
    Shelf -->|Down| Grid[All visible apps]
    Shelf -->|Hold Select| Move[Reorder]
    Move -->|Save or cancel| Shelf
    Art -->|Menu| Menu[Glass side menu]
    Shelf -->|Menu| Menu
    Menu --> Browse[Movies and TV shows]
    Menu --> Search[Search]
    Menu --> Library[Apps and folders]
    Browse --> App[Streaming app]
    Search --> App
    Shelf -->|Back or idle| Art
    Idle[System screensaver] -->|Optional dream service| Picture[Same artwork]
```

## Build and install

Use an Android-based Fire TV that accepts APKs and supports API 28 or newer. The device test target was Fire OS 7, Android 9. Launcher behavior, app visibility, deep links and system settings vary by device and software version.

1. Install JDK 21, Android SDK Platform 36, Build Tools 36.0.0 and Android SDK Platform Tools. Set `ANDROID_HOME` and put `adb` on your path. Open a shell in the project directory.
2. Follow [Amazon's ADB setup guide](https://developer.amazon.com/docs/fire-tv/connecting-adb-to-device). Turn on ADB debugging under **Settings → My Fire TV → Developer Options**. On devices that hide this menu, select the device name seven times under **About**.
3. On a trusted local network, enter the address shown under **About → Network**. Approve your own computer on the TV. The commands below use a POSIX shell and a single explicit device target.

```sh
./gradlew assembleDebug
printf 'Fire TV IP address? '
read -r TV_IP
export ANDROID_SERIAL="${TV_IP:?Enter the device address}:5555"
adb connect "$ANDROID_SERIAL"
adb devices
adb -s "$ANDROID_SERIAL" shell getprop ro.build.version.sdk
```

Check that the listed target says `device` and the API level is at least 28. Then install and launch TV Home.

```sh
adb -s "$ANDROID_SERIAL" install -r build/outputs/apk/debug/FireTvHome-debug.apk
adb -s "$ANDROID_SERIAL" shell am start -n za.co.digitalfreedom.tvhome/.WelcomeActivity
```

Keep your signing key private. Installing an update over an existing copy requires the same application ID and signing key. **Menu → Settings → Show at startup** defaults to on. Open the app once after installation. Fire OS may restrict automatic startup.

To quiet the stock launcher, open **Settings → Preferences → Featured Content** on Fire TV and turn off video and audio autoplay where available. Streaming apps manage their own previews and ads.

## Use your own artwork

Choose one local PNG, JPEG or WebP. A 1920 × 1080 landscape with important subjects away from the bottom and right edges works well. The debug build uses your image in place of the checked-in [landscape](src/main/res/drawable/welcome.xml). The app shows it on launch, during the optional Home transition and in the screensaver.

1. Keep the original file outside the repository. Open the project root and create the local resource directory.
2. Confirm that Git ignores the target path before copying anything. The command should print the ignored file path. Stop if it does not.
3. Replace the example source path below. For JPEG or WebP, use `welcome.jpg` or `welcome.webp` instead of `welcome.png` in both commands. Use the actual image format. Keep exactly one local file named `welcome` in the directory.

```sh
mkdir -p src/debug/res/drawable
git check-ignore src/debug/res/drawable/welcome.png
```

```sh
cp -i "/path/to/your/landscape.png" src/debug/res/drawable/welcome.png
./gradlew assembleDebug
```

Use the [installation commands](#build-and-install) after authorizing the TV. To change the picture, replace the local copy, rebuild and reinstall with the same signing key. To restore the stock illustration, move the local override out of the project and rebuild. If you previously used `src/main/res/drawable-nodpi/welcome.png`, move it out before using the debug override.

**Keep the personal APK private.** It embeds your image, including as the app icon and banner. Git ignores the local override and build output. Sharing an APK or a recording can still reveal the picture.

## Optional Home button

Home redirection is off by default. If your device offers the **TV Home** service under Accessibility, enable it there. In TV Home, select **☰ → Settings → Home button** and switch from **Amazon** to **TV Home**. Both settings are required. Leave the service off if you prefer to open the app manually.

The [service configuration](src/main/res/xml/home_service.xml) listens for window state changes from the Amazon launcher. It requests no window content or key filtering. When it sees a supported Home activity, it starts TV Home and temporarily covers the transition with a non-interactive picture. The overlay times out after 5.5 seconds. Amazon screens or a black frame can still appear during startup and transitions.

### On Fire OS builds without a service picker

On your own authorized device, you can inspect the service and the current accessibility configuration over ADB. Record both settings locally before making any change. An accessibility service is a privileged integration. Review its [implementation](src/main/java/za/co/digitalfreedom/tvhome/HomeService.java) before enabling it.

```sh
adb -s "$ANDROID_SERIAL" shell cmd package query-services --components \
  -a android.accessibilityservice.AccessibilityService -p za.co.digitalfreedom.tvhome
adb -s "$ANDROID_SERIAL" shell settings get secure enabled_accessibility_services
adb -s "$ANDROID_SERIAL" shell settings get secure accessibility_enabled
```

Only use the following example if the query lists `HomeService`, the current service list is `null` and the accessibility flag is `0`. It sets the entire service list. If another service is configured, leave it in place and use the system picker instead. Stop if Fire OS denies a command.

```sh
adb -s "$ANDROID_SERIAL" shell settings put secure enabled_accessibility_services \
  za.co.digitalfreedom.tvhome/.HomeService
adb -s "$ANDROID_SERIAL" shell settings put secure accessibility_enabled 1
```

To undo this exact example, recheck the service list first. **Only if TV Home is still the sole service** and the original values were `null` and `0`, run the following commands. If other services are now present, disable TV Home individually in system settings.

```sh
adb -s "$ANDROID_SERIAL" shell settings delete secure enabled_accessibility_services
adb -s "$ANDROID_SERIAL" shell settings put secure accessibility_enabled 0
```

## Optional screensaver

Fire OS controls idle and sleep timers. The [Android dream service](https://developer.android.com/reference/android/service/dreams/DreamService) displays just the picture. Use the system screensaver picker if available. On a device that permits changing the component via ADB, first record the original value somewhere private. Keep it until you restore the original screensaver.

```sh
adb -s "$ANDROID_SERIAL" shell settings get secure screensaver_components
adb -s "$ANDROID_SERIAL" shell cmd package query-services --components \
  -a android.service.dreams.DreamService -p za.co.digitalfreedom.tvhome
```

Continue only if the query lists `ArtworkDreamService` and you have saved the previous value. If Fire OS denies the change, leave the system setting alone.

```sh
adb -s "$ANDROID_SERIAL" shell settings put secure screensaver_components \
  za.co.digitalfreedom.tvhome/.ArtworkDreamService
adb -s "$ANDROID_SERIAL" shell settings get secure screensaver_components
```

## How discovery works

```mermaid
sequenceDiagram
    participant R as Remote
    participant T as TV Home
    participant P as Provider websites
    participant A as Installed streaming app
    R->>T: Browse or search
    opt No fresh in-memory catalog
        T->>P: Request public pages for visible providers
        P-->>T: Titles, links and image references
        T->>T: Classify, deduplicate and interleave results
    end
    T->>P: Request current and next cover pages
    T-->>R: Two rows of four titles
    R->>T: Select a title
    T->>A: Package-specific Android VIEW intent
    A-->>R: Playback, title details or sign-in
```

The app runs the index and search on the stick. There is no separate backend, account import or catalog aggregator. Catalog requests go directly to the supported providers. Images come from the image hosts referenced by those providers. Requests expose normal network information such as the device's public IP address. Search terms are matched locally.

| Source | Coverage |
| --- | --- |
| [Netflix movies](https://www.netflix.com/de/browse/genre/34399) and [TV shows](https://www.netflix.com/de/browse/genre/83) | Public genre pages and new-release rows, with support for the Italian regional redirect |
| [Prime Video](https://www.primevideo.com/-/de/collection/newandupcoming) | Recently added Prime rows, excluding rental and add-on rows |
| [Disney+](https://www.disney.de/) | Featured Disney+ links and up to eight detail lookups to classify unknown types |
| [Apple TV](https://tv.apple.com/de) | Public movie and show links, using the new releases section for browsing |

The interface is in English. Provider matching uses German storefront headings and selected Italian labels. Titles can appear in the language supplied by the provider. These pages are samples of the catalog. Availability, markup, regional redirects and subscriptions can change the results. A provider with no usable data may be missing. An unclassified title can appear in search without appearing in a release row.

Movies and shows share a 30-minute in-memory catalog. Covers are fetched for the visible page and prefetched for the next one. Press **☰** in the browser to reload. A failed image leaves the title selectable.

**Continue watching** keeps up to twelve links opened here, in private app preferences. Clear them from that menu. Playback history from other apps stays with those apps. A title link may start playback, show details or prompt for a profile, sign-in or subscription. If no title handler is available, TV Home tries the app's main screen.

## Restore the original experience

1. Switch **Home button** to **Amazon** and **Show at startup** to **Off**. Disable the optional TV Home accessibility service in system settings.
2. If you changed the screensaver, restore its original selection before uninstalling. If the original ADB value was `null`, run `adb -s "$ANDROID_SERIAL" shell settings delete secure screensaver_components`. Otherwise use `adb -s "$ANDROID_SERIAL" shell settings put secure screensaver_components 'ORIGINAL_VALUE'` with your saved component list.
3. Press Home and confirm the Amazon screen appears. Restore your autoplay preferences if desired. Uninstalling removes the app's local order, folders and history.

```sh
adb -s "$ANDROID_SERIAL" uninstall za.co.digitalfreedom.tvhome
adb disconnect "$ANDROID_SERIAL"
```

Turn off ADB debugging when finished, including after installation if you plan to keep the app. No firmware flash or factory reset is required.

## Verify changes

```sh
./gradlew testDebugUnitTest --tests 'za.co.digitalfreedom.tvhome.*Test'
```

The tests cover order restoration, folder membership, recent apps, provider parsing, image association, title links and page boundaries. On a TV, also check focus, cancel and save a move, cross the right edge of both rows and return from a streaming app. Verify optional Home and screensaver behavior separately on the target device.
