# Changelog

## v2.5.3

- Auto-apply now stays completely off in the background, activating only while applying changes and shutting down right afterward.
- When kept enabled manually, the helper sleeps with zero event traffic while idle.
- Cleaned up string formatting and removed remaining build revision metadata from the APK.

## v2.5.2

- Fixed a compatibility issue when reading installed Gboard info on Android 12L.
- Switched to modern Android 12+ backup rules that preserve user notes, snapshots, and watchlist settings while excluding temporary cache files.
- Removed unused preview dependencies, unused text strings, redundant library metadata, and legacy signing data to keep the APK clean and compact (~2.8 MB).
- Refreshed app documentation, screenshots, and icon previews in EN and RU.

## v2.5.1

- Fixed an issue where applying changes could select the wrong control inside a flag card instead of opening the edit dialog.
- Improved reliability when saving flag changes before Gboard restarts so updates are written and confirmed cleanly.
- Changing the app icon style or theme no longer closes the app immediately; the new icon applies when you leave the app.

## v2.5.0

- Smoother fast-scrolling in long flag lists.
- Gboard settings no longer remain open in the background after applying changes.
- Updated progress and confirmation overlay with a reverse wave countdown, recent action list, and automatic verification that changes took effect.
- Redesigned high-contrast Material 3 Expressive app icons with explicit Auto / Light / Dark choice in Settings.
- Added importing and applying flag profiles from JSON or TXT files in Settings with preview, compatibility warnings, and automatic backup.
- Updated built-in and online flag catalog with expanded verified descriptions, phone-ready presets, and compatibility checks.

## v2.4.0

- Updated interface to Material 3 Expressive: floating bottom navigation, morphing chips and grouped switches, grouped settings and backup cards, and pull-to-refresh.
- Long flag names in the main list now wrap onto multiple lines with consistent font sizing instead of being truncated.
- Made primary action buttons visually distinct across all screens, cards, and confirmation dialogs.
- Replaced technical and outdated wording in descriptions and refreshed English screenshots.
- Added Predictive Back support on Android 14 and newer.

## v2.3.0

- Applying changes and restoring backups now run behind a clean in-app progress screen with a cancel button.
- Reduced the time needed to apply and clear individual flags.
- Time Machine now chooses a shorter restore route when reverting many flags at once.
- Added a color-matched header inside the open flag detail card.

## v2.2.1

- Fixed launching Gboard's developer options on newer Gboard builds.
- Fixed toggling boolean flags automatically.
- Added live status re-checks before applying changes.

## v2.2.0

- Added live reading of current flag values and layers, plus automatic restart after edits.
- Added Time Machine snapshots, one-tap restore confirmation, and protected reset to defaults.
- Added installed Gboard version and build info, floating search button, fast scrollbar, in-app language switcher (EN / RU), and switchable minimal icons.
- Reduced APK size through release optimization.
