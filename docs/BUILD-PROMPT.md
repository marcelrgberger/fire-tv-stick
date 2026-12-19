# Build TV Home from scratch

This is a reusable specification of the app in this repository. For the exact checked-in implementation, [build the existing source](../README.md#build-and-install). To recreate it in an empty directory, copy the entire block below. Keep the original picture on your computer. The input is a local file path.

```text
Build a complete working native Android app called TV Home for an Android-based
Fire TV Stick. Work in the current project directory. Deliver all source,
resources, Gradle wrapper, focused tests and a readable README. Implement the
features, run the build and report what you actually verified. Do not stop at
wireframes, sample data or pseudocode.

Inputs
- Use my own local background image. Ask me for the local path if I have not
  supplied one. Do not upload, publish, retouch, add text to or overwrite it.
  If I have no image ready, keep a built-in neutral 16:9 vector landscape.
- Use English interface text. Render the date and time in the device locale.
- Use Java 17, JDK 21, Gradle 8.13, Android Gradle Plugin 8.13.2, compile and
  target SDK 36, minimum SDK 28 and JUnit 4.13.2. Use a single application
  module at the project root, named FireTvHome. Set the application ID to
  za.co.digitalfreedom.tvhome. Use Android platform views and services.
- Implement everything locally on the stick. No companion server, catalog
  aggregator, analytics, account import, API keys or paid model calls.
  Network access is only for the four providers and their artwork hosts.

Build the interface in this order

1. Artwork and navigation
   Use a landscape, singleTask WelcomeActivity with ordinary and Leanback
   launcher entries. A touchscreen is optional. Disable app backups. Start on
   silent, full-bleed, center-cropped artwork. No tiles, clock, ads or overlays
   on the idle picture. Use a 960 by 540 design grid scaled to the display.
   Use one drawable named welcome for the activity, optional Home transition,
   screensaver, app icon and banner. Put the neutral vector in
   src/main/res/drawable/welcome.xml. Ignore src/debug/res/drawable/welcome.*
   in Git before copying the personal image there as welcome.png, welcome.jpg
   or welcome.webp, matching its real format. Keep exactly one local override.
   Never commit the picture, signed builds, private paths, device information,
   logs, screenshots, settings, signing keys, credentials or build output.

2. App shelf
   Select or an arrow reveals six rounded, logo-only tiles near the bottom.
   Swallow the opening key release so it cannot launch the first app. Use
   installed app banners, falling back to icons. Fill the rounded area without
   stretching the logo, keep accessible labels, and lift and enlarge focus.
   Down expands into a scrollable six-column grid. Clamp movement on short
   rows. Back returns to the first row and then to the picture. Up from the
   shelf also returns to artwork. Hide the shelf after 60 seconds of inactivity.
   Pause this timer while a dialog is open. Leave other apps alone.
   Query exported MAIN activities in both launcher categories, deduplicate
   by package and exclude this app. Prioritize Netflix, Prime Video, Disney+,
   YouTube, Apple TV and Spotify if installed. Include Amazon Music, Photos
   and Silk where available. Filter other system tools and alphabetize the rest.
   Keep Settings fixed at the end.

3. Personalization
   Hold Select on an app or folder to enter move mode with a distinct outline
   and remote hints. Arrows insert the tile at its next position across rows.
   A short Select saves. Back, pause, Home or timeout cancels and restores
   the original order. Ignore long-press repeats and the final button release.
   Menu while moving an app cancels the draft and opens its options.
   Persist order, hidden packages, folder assignments and up to six unique
   recent launches in private SharedPreferences. Drop missing apps on restore,
   append newly installed ones and preserve the relative order of the rest.
   Support named folders, adding and removing members, a four-icon preview,
   hide and restore, and no empty folder tiles. Never uninstall a hidden app.

4. Glass controls
   Use an original TV interface with translucent materials, soft highlights,
   rounded borders, legible contrast, a white focus capsule and small line icons.
   Derive the frosted texture from a small downsample of the local wallpaper
   so it works on Android 9. Avoid expensive real-time blur. Show weekday, date
   and time in a glass capsule at top left while browsing apps. Keep it clear
   of the panel and edit hints. Show it beside the counter in the cover browser.
   Menu (three lines) opens a right-hand panel with the first choice focused.
   Include New movies, New TV shows, Search, Continue watching, Recent apps,
   Apps and folders, Sleep settings, and Settings. Menu or Back closes the
   panel. Do not let the opening key release dismiss it. Search and new folder
   accept remote keyboard input. Link only to available system settings for
   network, display and sound, apps and device information. Sleep settings
   opens the Fire TV device panel for the owner to choose Sleep.

5. Real catalog and search
   Only query installed, visible Netflix, Prime Video, Disney+ and Apple TV.
   Read their public pages directly over HTTPS when browsing or searching.
   Use these starting points and verify the current layout before coding.
   Netflix movies   https://www.netflix.com/de/browse/genre/34399
   Netflix shows    https://www.netflix.com/de/browse/genre/83
   Prime Video      https://www.primevideo.com/-/de/collection/newandupcoming
   Disney+          https://www.disney.de/
   Apple TV         https://tv.apple.com/de
   Keep title, provider, validated title URL, cover URL, release flag and a
   nullable movie/show classification. Parse localized new-release headings
   separately from search results. Support the Italian regional Netflix
   response using fixed Netflix paths. For Prime use recently included rows,
   excluding rental and add-on rows. For Disney+ inspect up to eight official
   detail pages when the media type is unknown. Use Apple movie/show paths.
   Keep unknown types searchable but out of the release rows. Deduplicate
   links within each source and interleave providers in each release list.
   Search visible apps and downloaded titles locally, ignoring case.
   Do not send search text or viewing history to a server.
   Use background I/O, finite timeouts, a 3,000,000-character page cap and
   strict HTTPS host and path checks. Reject arbitrary redirects. Use one
   shared 30-minute memory cache, join in-progress loads and invalidate stale
   requests after visibility changes. Return partial results and identify
   unavailable sources. Offer refresh and an honest empty state. A public
   page represents only a portion of the subscription catalog.

6. Cover browser and playback
   Load the available movie and show lists together. Do not require a separate
   More button. Show two rows of four large landscape cards with artwork,
   title, provider, a bright focus ring, position and total, full selected
   title and compact remote hints. For tall posters show the whole cover with
   a softly blurred color extension at the sides. Up and Down change row.
   Left and Right cross pages at the outer edges, keeping the row when possible.
   Make the last partial page reachable. Menu refreshes and Back dismisses.
   Fetch visible covers first and prefetch the next eight. Restrict images
   to provider artwork hosts under nflxso.net, m.media-amazon.com,
   lumiere-a.akamaihd.net and the Apple mzstatic.com image hosts. Enforce
   exact hosts or subdomain boundaries. Do not follow image redirects.
   Use three workers, at most 1 MiB per file, validate dimensions before
   decoding, sample down and keep a 10 MiB bitmap LRU cache. Never assign
   a late image to a recycled tile. Keep titles usable when images fail.
   Stop work when the activity is destroyed.
   On Select send an ACTION_VIEW intent to the matching package only.
   Use com.netflix.ninja with /watch/{id} for movies and the title page for
   shows, com.amazon.firebat with https://app.primevideo.com/detail?gti={id},
   com.disney.disneyplus with the official Disney+ title link, and
   com.apple.atve.amazon.appletv with the official Apple TV link.
   Resolve the intent first. If unavailable, open the provider app and tell
   the user to select the title there. Handle missing apps gracefully.
   Keep the last twelve distinct successfully dispatched title links locally
   for Continue watching, hide unavailable providers, skip outdated entries
   and offer Clear history. The provider handles sign-in, availability,
   subscriptions, profiles, playback and resume position. Do not promise
   automatic playback or infer anyone's watch history.

7. Boot, Home and idle
   Request INTERNET and RECEIVE_BOOT_COMPLETED. Use a non-exported BootReceiver
   with a startup preference enabled by default. Launch only on BOOT_COMPLETED
   when enabled. Explain that Fire OS can limit background starts.
   Leave Home redirection off by default. Offer a separate switch that works
   only with an explicitly enabled AccessibilityService. Protect HomeService
   with BIND_ACCESSIBILITY_SERVICE. Subscribe only to window state changes
   from com.amazon.tv.launcher. React only to its ui.HomeActivity and
   ui.HomeActivity_vNext. No screen content retrieval or key filtering.
   Show a non-touchable, non-focusable artwork overlay during handoff.
   Clear it on focus, interruption, failure, destruction or after 5.5 seconds.
   Prevent duplicate transitions. Keep the original launcher available.
   Add a full-screen non-interactive ArtworkDreamService protected by
   BIND_DREAM_SERVICE. Show the same image alone, dim normally and allow
   wake and sleep. Preserve the system's timers. Never modify firmware,
   disable system packages or silently grant privileges.

8. Prove it works
   Write failing tests first for ordering, cancellation, hidden apps, folders,
   recent entries, provider parsing, unsafe links, cover pairing and edge
   navigation. Implement and run the focused tests and assembleDebug.
   Check the APK package and permissions. Verify a local wallpaper build
   and a second build with the neutral fallback. Document remote controls,
   build, installation, optional Home and screensaver setup, recovery and
   limitations in English with Mermaid diagrams. Report the APK path and
   tests run. Do not publish, install, reboot or change any device settings
   as part of this build. Leave device setup for a separate authorized step.
```

[Set up an authorized device and mirror the screen](FIRE-TV-SETUP.md) · [Walk through the implementation](HOW-IT-WORKS.md)
