# T-221 – Start page in the IBO arrangement, picture fills the screen

## Goal
Maintainer (18 Dec 2026, screenshots of IBO Player Pro): the picture must fill the whole screen (his screenshots show black bars above and
below), and the start page should look like the reference dashboard: a large banner for the selected channel with its name, the running
show and a "Watch now" action, and a row of large tiles (Live, Movies, Series, Catch Up, Search, Change playlist, Settings). The Live TV
page should read like the reference list: categories with counts on the left, channels with number, logo and name, and the preview on the
right with Catch Up / Favourite / Full screen under it.

## Changes
- `General.kt`: `defaultAspect` defaults to 1 ("Crop": the picture fills the screen, the overhang is cut) instead of 0 ("Fit"); the
  setting itself is unchanged and stays in Settings > Player. `homeTiles` defaults to true, so the tile row is visible.
- `HomeHeroLogic.kt` (new, pure): which channel the banner shows (focused channel, else last watched, else first favorite, else first
  channel), the order of the tiles and the subtitle of the Catch Up tile. Covered by `HomeHeroLogicTest`.
- `LiveHero.kt` (new): the banner for the start page: channel picture (last frame seen of the channel, otherwise the logo on a colour
  glow), LIVE badge and category, channel name, running show with time and progress, "Watch now" (focus target of the start page) and
  the favorite switch, plus the "Favorites" pill at the top right. Reads the focused channel itself, so a focus change in the rows
  rebuilds only this block.
- `HomeScreen.kt`: tab 0 uses `LiveHero` while there are live channels (the slideshow stays on Movies and Series); the tile list is the
  one of the reference; the Live TV tab gets the archive callback.
- `HomeParts.kt`: `QuickTile` gained `aicon` (a tile that is not a sidebar area, e.g. Playlists); the tile is taller with the icon above
  the label and the count below; four motifs added to `tileArt` (Catch Up, Search, Playlists, Settings).
- `Ui.kt`: four tile tones (`TileCatchup`, `TileSearch`, `TilePlaylist`, `TileSettings`).
- `LiveTab.kt`: `LivePreviewPane` replaces the text panel on the right (channel picture, Catch Up / Favorites / Full screen, running show
  underneath); the running preview is behind the existing switch "Preview in the TV guide" because it needs a second connection.
- `ArchivePage.kt`, `Nav.kt`: the Archive page opens at the channel the Live TV preview asked for (`AppNav.archiveChannel`).
- `DictR11.kt` (new) and `Lang.kt`: three new texts in all app languages.
- `app/build.gradle.kts`: versionName 1.1.0, versionCode 3.

## Design decisions
- The banner shows a channel and not a poster: the reference puts live TV first, and the start page then answers "what is on now" at
  once. The slideshow is kept for Movies and Series, so nothing is lost.
- The tiles stay in the app's own colours (per area) instead of the reference's neutral grey: the maintainer asked to keep his accent.
  They are taller and centred like the reference, and readable from three metres (20 sp label, 15 sp count).
- "Change playlist" opens Settings > Playlists instead of switching blindly: the playlist list there shows what is being switched to.
- The running preview in Live TV reuses the existing switch "Preview in the TV guide" (default off): a second connection of the
  provider is needed for it, exactly like the small picture in the guide.

## Not changed
GPL-3.0 and the upstream attribution, the repository's workflows and releases, secrets and signing, SharedPreferences keys and stored
formats, the player core, and the sidebar (Favorites and My list stay there).

## Acceptance criteria
1. Live TV and full screen fill the panel without black bars; "Fit" is still reachable in the player settings.
2. The start page shows the selected channel with name, running show and "Watch now", and the tile row of the reference below it.
3. Live TV: categories with counts on the left, channels with number, logo and name, preview on the right with Catch Up, Favorites and
   Full screen under it.
4. D-pad only: the banner action is the first focus target, Right from the channel list reaches the preview actions, Back still works.
5. `./gradlew testDebugUnitTest` passes, including `HomeHeroLogicTest` and `BillboardLogicTest`.

## Risks
The start page looks different for every user of the fork (intended). A wrong aspect default crops channels that send 4:3 in a 16:9
frame; the setting is one press away in the player menu. The extra preview connection is off by default.

## Test results
See the end of this file after the build.
