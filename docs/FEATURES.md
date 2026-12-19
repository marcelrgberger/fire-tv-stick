# TV Home feature guide

The **Select** button is the center of the directional ring. **Menu** is the button with three horizontal lines (☰). **Home** is the house. You can operate the interface with the remote alone.

[View the screenshots](../README.md#screenshots) · [Install and mirror](FIRE-TV-SETUP.md) · [Read the implementation guide](HOW-IT-WORKS.md)

## Start on your picture

![Built-in mountain landscape with the controls hidden](previews/artwork.png)

TV Home opens on a silent, full-screen picture. The default landscape works offline. [Use a local photo or illustration](../README.md#use-your-own-artwork) to personalize the screen. The picture fills the TV, so an image with a different aspect ratio may lose some of its edges. The same image supplies the glass texture, optional screensaver, Home transition, icon and banner.

Press **Select** or an arrow to reveal the shelf. The first press only reveals the apps. Press **Menu** from the picture to go straight to the side panel.

## Launch and organize apps

![Six logo tiles and a date and time capsule](previews/home.png)

- **Shelf**. The first six tiles form your shortcuts. The focused logo grows. The date and time appear opposite the menu. Move left or right and press Select to launch.
- **Grid**. Press Down to reveal additional rows. The last row may be shorter. Settings is always last. Back returns from a lower row to the shelf, then to the picture. Up from the top row also hides the grid.
- **Idle display**. The app shelf hides after one minute without input. Open dialogs suspend this timer. Fire OS controls the separate system screensaver and sleep timers.
- **Installed apps**. TV Home uses the banners and icons installed on the device. Available apps vary by model, region and installed software. Some system tools are filtered out. Reopen the shelf after installing or removing apps.

### Rearrange the shelf

1. Hold Select on an app or folder until the gold outline and instructions appear.
2. Use the arrows to move the tile. The surrounding tiles shift to make room. Move a favorite into the first six positions to put it on the shelf.
3. Tap Select to save. Press Back to abandon the move. Leaving the activity or timing out cancels an unfinished move. Settings stays in place.

### Folders and hidden apps

Open **Menu → Apps and folders** and select an app. A shortcut is to hold Select on the tile, then press Menu. This cancels the draft move and opens that app's options.

| Choice | What happens |
| --- | --- |
| New folder | Enter a name with the on-screen keyboard and confirm. The selected app becomes the first member |
| Move to folder | Select an existing folder to add the app. A folder tile previews up to four member icons |
| Remove from folder | Return the app to the grid. A folder with no visible members disappears |
| Hide | Remove the app from this interface. The installed app and its data stay on the stick |
| Hidden apps | Select an entry to restore it. This option sits at the top of **Apps and folders** |

Select a folder tile to see its members, then select an app to launch it. Hiding an app is a layout preference. It does not prevent someone from opening that app through Fire OS.

## Use the glass side menu

![The Menu button opens eight actions over the shelf](previews/controls.png)

**Up** and **Down** move the highlight. **Select** opens the highlighted choice. **Back** dismisses the current panel. In the main side menu, pressing **Menu** again also closes it.

| Menu item | Purpose |
| --- | --- |
| New movies | Browse recent movie listings from supported services |
| New TV shows | Browse series in a separate two-row view |
| Search | Match visible apps and titles in the local catalog |
| Continue watching | Reopen up to twelve recent title links or clear the local list |
| Recent apps | Quickly reopen up to six different apps launched here, most recent first |
| Apps and folders | Group apps, hide them or bring them back |
| Sleep settings | Open the Fire TV device panel and choose Sleep if available |
| Settings | Change startup and Home preferences or open supported Fire OS settings |

## Browse movies and series

![Two rows of movies with the first card selected](previews/movies.png)

The first visit loads both lists. A loading panel appears while the stick requests public pages for the installed, visible providers. Loading time depends on network speed and provider responses. You can press Back while waiting. The app can reuse the result for 30 minutes. Netflix, Prime Video, Disney+ and Apple TV are the only catalog sources. Other installed apps remain launchable.

The first page mixes providers while keeping each provider's order. Each card shows artwork, a title and a service. The white frame marks your selection. The footer repeats the selected title with more space, and the counter shows its position in the list. Portrait artwork is centered with softly colored sides.

![A separate page for new shows with the position and total in the upper right](previews/shows.png)

| Button | In a release browser |
| --- | --- |
| Left / Right | Move within a row. Cross a page edge to browse eight more titles. The current row is kept when possible |
| Up / Down | Switch rows. On a partial last page, focus stops at an available title |
| Select | Ask the corresponding streaming app to open the selected title |
| Menu | Refresh the catalog and return to the beginning of the selected list |
| Back | Close the browser and return to the underlying app grid |

The next page's covers load in the background. A missing image leaves the title selectable. Provider pages can be regional, slow, incomplete or temporarily unavailable. The UI can show results from the remaining services. Listings can include titles in the local storefront language. A listing does not establish that a subscription includes the title.

## Search, continue watching and recent apps

![Search results for Dune on two different streaming services](previews/search.png)

**Search** accepts a complete title or just part of a word. Type with the TV keyboard and confirm. Matching apps appear as individual choices. Select **Movies and TV shows** to open the matching cover grid. The number beside this choice is the result count. Choose **Search again** to change the query. If a title has no confirmed media type, search can still find it. The query stays on the stick.

**Opening a title** uses a link specifically addressed to the matching installed app. Netflix movies use a playback link. Series and other providers use title or detail links. The streaming service decides whether to play, show details, request a profile or require sign-in. If the device has no handler for that title link, TV Home tries the app's normal start screen.

A link can resolve successfully and still lead to a provider's home screen. In particular, Prime Video can open its start page instead of the selected movie. In that case, search for the title inside the provider app. A sign-in screen, profile picker or privacy dialog can also take priority over a title link.

**Continue watching** remembers successfully opened links from TV Home. It cannot see viewing progress or titles played directly inside a provider. The provider handles resuming. **Clear history** clears the local title links only. It leaves service accounts, playback history and the separate recent-app list alone.

**Recent apps** tracks app launches through TV Home. Opening the same app again moves it to the front. Apps that are hidden or no longer available are omitted.

## Startup, display and device settings

Open the gear tile or **Menu → Settings**. Select a switch to change it. Select **Back to apps** to return. Network, display and sound, app management and device details appear when Fire OS exposes a compatible settings screen.

- **Show at startup** defaults to on. Open TV Home once after installation. After a full restart it requests the artwork screen. Fire OS can delay or block automatic launch.
- **Home button** defaults to Amazon. Returning Home requires both the in-app switch and the explicitly enabled TV Home accessibility service. The picture can briefly cover the handoff. The Amazon launcher remains installed and can appear during transitions.
- **Screensaver** is an optional Fire OS selection. It shows the same picture alone and leaves wake and sleep behavior to the system. Waking can bring back the previous app.
- **Quiet stock previews** are a separate system preference. Turn off both featured-content autoplay switches in Fire TV settings. TV Home does not change advertisements or purchase requirements inside streaming apps.
- **Mirror or record** the interface on a computer with [scrcpy over Wi-Fi](FIRE-TV-SETUP.md#3-mirror-the-tv-over-wi-fi-with-scrcpy). This is an optional development tool. Everyday use requires no computer.

[Configure startup, Home and idle separately](FIRE-TV-SETUP.md#4-install-and-configure-startup) · [Restore the original experience](../README.md#restore-the-original-experience)
