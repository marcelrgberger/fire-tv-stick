# How to build the interface

Start with the remote. A TV can show 100 titles, but the person on the sofa needs to know which one will open when they press Select. Build the picture, focus movement and Back behavior first. Add network data after those interactions work offline.

Use the [complete build prompt](BUILD-PROMPT.md) to start from an empty directory or read the [source](../src/main/java/za/co/digitalfreedom/tvhome) beside these steps. The [device guide](FIRE-TV-SETUP.md) covers developer mode, mirroring, installation and startup.

## 1. Give one picture four jobs

Create a single Android application with the [build settings](../build.gradle) and [manifest](../src/main/AndroidManifest.xml) in this project. Make the activity landscape and full-screen. Declare both launcher categories and use a single task so a second launch returns to the artwork.

Use the same resource ID, `R.drawable.welcome`, for the activity, the Home transition, the screensaver and the app icon/banner. The checked-in vector works on a clean checkout. For a personal build, [supply a local debug resource](../README.md#use-your-own-artwork) with that resource name. Android merges the debug variant over the main resource during the build.

```mermaid
flowchart TD
    Base[Neutral vector in main] --> Merge[Android resource merge]
    Local[Optional local debug image] -->|Overrides the same name| Merge
    Merge --> Resource[R.drawable.welcome]
    Resource --> Art[Full screen picture]
    Resource --> Overlay[Home transition]
    Resource --> Dream[Idle picture]
    Resource --> Icon[App icon and banner]
    Resource --> Blur[Small texture for glass panels]
```

On the artwork view use `CENTER_CROP` so the aspect ratio survives. Place important subjects away from the bottom strip and right edge where the shelf and side menu appear. Keep any lettering inside the safe area of the picture. The app adds no text to the idle wallpaper.

## 2. Make the remote predictable

In [WelcomeActivity](../src/main/java/za/co/digitalfreedom/tvhome/WelcomeActivity.java), keep separate artwork and menu layers in a FrameLayout. Scale a 960 × 540 layout by the smaller of the width and height ratios. On a 1920 × 1080 display each design unit maps to two pixels.

Track the key that opened the shelf. Consume its repeats and key-up event. Otherwise the release can click the newly focused app. Treat a short Select and a long Select as different actions. Give dialogs their own Menu handler and explicitly focus the first action.

```mermaid
stateDiagram-v2
    [*] --> Artwork
    Artwork --> Shelf : Select or arrow
    Artwork --> Panel : Menu
    Shelf --> Grid : Down
    Grid --> Shelf : Back
    Shelf --> Panel : Menu
    Shelf --> Moving : Hold Select
    Grid --> Moving : Hold Select
    Moving --> Moving : Arrow
    Moving --> Shelf : Save or cancel on first row
    Moving --> Grid : Save or cancel on lower row
    Moving --> Artwork : Idle cancels
    Panel --> Browser : Movies or shows
    Browser --> Shelf : Back from first row context
    Panel --> Shelf : Back from first row context
    Shelf --> Artwork : Back or idle
```

For a quick check, press Select once from the picture. The first logo should grow, with no app launch. Hold Select, move down and right, then press Back. The original order should reappear. Repeat and press Select to save. Reopen the app to check persistence.

## 3. Build the shelf from installed apps

[TvCatalog](../src/main/java/za/co/digitalfreedom/tvhome/TvCatalog.java) queries the Android package manager. Deduplicate by package ID, prefer TV launchers and filter irrelevant system apps. [AppLibrary](../src/main/java/za/co/digitalfreedom/tvhome/AppLibrary.java) keeps preferences separate from the current installed-app list.

[AppOrder](../src/main/java/za/co/digitalfreedom/tvhome/AppOrder.java) restores only available entries, removes duplicates and appends new ones. Group visible folder members into a single tile. For a move, remember the starting index and insert the selected tile at its next position. On cancel insert it back at the starting index. Only saving writes the new order. The gear sits outside that movable list.

[AppTile](../src/main/java/za/co/digitalfreedom/tvhome/AppTile.java) fits the banner or icon into a rounded rectangle. A clamped bitmap shader extends the edge colors into unused space. The focused tile scales up, and the moving tile gets a gold outline. The visible shelf stays logo-only. Each tile still has a content description.

## 4. Make the glass legible on a TV

[GlassPanel](../src/main/java/za/co/digitalfreedom/tvhome/GlassPanel.java) draws a rounded fill and a fine gradient rim. [GlassMenu](../src/main/java/za/co/digitalfreedom/tvhome/GlassMenu.java) uses one right-hand panel with a single bright selection. The background texture comes from drawing the wallpaper into a 32 × 18 bitmap and enlarging it with filtering. This keeps work small on Android 9. There is no screen capture.

Keep date and time together in a TextClock. Place it opposite the menu. In the browser, move it next to the result count. Keep the clock and the app shelf off the actual screensaver.

## 5. Turn public listings into browsable rows

[Program](../src/main/java/za/co/digitalfreedom/tvhome/Program.java) contains the supported pages and parsing rules. [ProgramCatalog](../src/main/java/za/co/digitalfreedom/tvhome/ProgramCatalog.java) loads data for visible providers. Each result carries a title, provider, target link, image URL, release flag and optional media type.

1. Fetch a fixed provider page off the UI thread, cap its size and check the response. Treat a missing provider as a partial result.
2. Keep links on the expected provider host and path. Associate each image with its own card. Ignore unknown destinations. An Apple poster, a Netflix CSS background and an image immediately after a Prime link need different extraction rules.
3. Identify the release section, split movies and TV shows, and keep unclassified entries available to search. Deduplicate per source. Take one item from each provider in turn so the first screen can show all four.
4. Keep one in-memory catalog for 30 minutes. [MediaMenu](../src/main/java/za/co/digitalfreedom/tvhome/MediaMenu.java) reuses the result and runs local search. The Menu key inside the browser requests a refresh.

[CoverBrowser](../src/main/java/za/co/digitalfreedom/tvhome/CoverBrowser.java) reuses eight cards. [CoverGrid](../src/main/java/za/co/digitalfreedom/tvhome/CoverGrid.java) keeps the row when changing pages. For example, with zero-based indexes, Right from slot 3 selects slot 8 and Right from slot 7 selects slot 12. On a short final page the last available item is the limit.

[CoverLoader](../src/main/java/za/co/digitalfreedom/tvhome/CoverLoader.java) prioritizes visible art, then the next page. It checks size before decoding, caches bitmaps and checks the requested URL before displaying a late result. For portrait covers, the full image sits on a soft, color-matched background.

## 6. Hand playback to the right app

Use an Android VIEW intent with the validated title link and the matching package. Resolve it before launch, fall back to the app launcher if necessary and keep the user informed. A resolved intent proves that a handler exists. Streaming services decide what actually plays.

Store recent app IDs and title links separately. The former power **Recent apps**. The latter power **Continue watching** and can be cleared. Neither requires reading another app's account or private storage.

## 7. Connect boot, Home and idle separately

| Component | Responsibility | Default |
| --- | --- | --- |
| [BootReceiver](../src/main/java/za/co/digitalfreedom/tvhome/BootReceiver.java) | Responds to a completed boot when startup is enabled | On after first launch, subject to Fire OS |
| [HomeService](../src/main/java/za/co/digitalfreedom/tvhome/HomeService.java) | Recognizes supported Amazon Home windows and requests the artwork | Off until both switches are enabled |
| [ArtworkDreamService](../src/main/java/za/co/digitalfreedom/tvhome/ArtworkDreamService.java) | Displays the picture during the system screensaver | Requires explicit selection |
| [HomeOptions](../src/main/java/za/co/digitalfreedom/tvhome/HomeOptions.java) | Saves the two app preferences independently | Stored locally |

The [setup checklist](FIRE-TV-SETUP.md#4-install-and-configure-startup) verifies each trigger independently. A manual launch cannot verify boot. A successful Home action cannot verify wake.

## 8. Check the build before filming

Use [the test command](../README.md#verify-changes). Test on an authorized TV as well. Focus, delays, overlays, provider availability and streaming app behavior depend on the target device.

A short demo can start on the clean picture, reveal the shelf, move a tile and cancel, open the side panel, cross a page boundary in each browser and return Home. Use [scrcpy](FIRE-TV-SETUP.md#3-mirror-the-tv-over-wi-fi-with-scrcpy) for the interface. Keep setup screens, network details and private media out of the take.
