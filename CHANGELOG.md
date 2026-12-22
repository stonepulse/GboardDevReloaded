# Changelog

## v2.4.0 — Authentic Material 3 Expressive Redesign (2026-12-22)

- **Upgraded to `androidx.compose.material3:material3:1.5.0-alpha18`:** Compatible with `AGP 8.9.1` and `compileSdk = 36` while unlocking full M3 Expressive APIs (`MaterialExpressiveTheme`, `MotionScheme.expressive()`, `ContainedLoadingIndicator`, `PullToRefreshDefaults.LoadingIndicator`).
- **Exact M3E Tokens, Springs & Typography (`Theme.kt`):** Added `M3ETokens` (10-step corner scale, optical nesting formula, grouped card shape helper, exact expressive Spatial & Effects spring specs), `M3EEmphasizedTypography`, and negative dark-mode `FontVariation.grade(-25)` for `GoogleSansFlex`.
- **Modular M3E Components (`ExpressiveComponents.kt`):** Added `ExpressiveMorphChip`, `ConnectedMorphButtonGroup`, `ExpressiveFloatingNavDock`, TopAppBar `ExpressiveActionSplitButton`, `ExpressiveHeroActionButton` (clear high-emphasis primary CTA hierarchy across every screen, card, and dialog), `ExpressiveLoadingBadge`, and `ExpressiveGroupedItemSurface`.
- **Full Flag Name Wrapping & Audit:** Removed single-line ellipsis truncation on flag IDs in the main list so full names wrap cleanly with consistent typography; hoisted `SemanticPalette` via `CompositionLocalProvider`; enabled Android 14+ Predictive Back; updated stale hardcoded counts and achieved 0 Kotlin compiler warnings.
- **Refreshed English Screenshots & Compact Release APK:** `2.7 MB` signed R8 release APK (`2,833,446` bytes, Signature Scheme v3 verified).

## v2.3.0 — Turbo Non-Root Engine & Overlay Curtain (2026-12-22)

- **Direct `FlagEditorFragment` Launch (`GboardLauncher.kt`):** Opens `FlagEditorFragment` directly (~99 ms) via `settings_header_flag_editor>root` with fallback to `DeveloperSettingsFragment`.
- **Seamless Material You Overlay (`ApplyingOverlayController.kt`):** Pure-View opaque `TYPE_ACCESSIBILITY_OVERLAY` progress curtain (< 6 KB APK impact) hiding Gboard UI during apply and restore operations.
- **Zero-Debounce Event-Driven Engine (`GboardAccessibilityService.kt`):** Exact regex search (`^flagId$`), multi-window lookup, structural language-independent selectors, and instant dialog-free `Clear all overrides`. Measured live on Pixel 11 Pro XL: **305 ms** to set a boolean flag, **217 ms** to clear an override (~7x faster than v2.2.1).
- **Smart Time Machine Restore Planner (`TimeMachineManager.kt`):** Automatically compares `DELTA` vs `CLEAR_ALL_AND_REPLAY` and picks the fastest restore route with duration estimate.
- **Color-Matched Open Flag Card:** Added matching drag handle color and tonal Hero Card header with top accent bar in `FlagDetailSheet`.

## v2.2.1 — Auto-Apply Hotfix (2026-12-22)

- **Fixed Developer Options launch intent (`GboardLauncher.kt`):** Removed hardcoded `ENTER_PREF_HEADER` / `FRAGMENT_HEADER_PREFERENCE_KEY` (`0x7f150b4b`) which crashed Gboard `18.8.4 beta`'s `SettingsActivity` with `Resources$NotFoundException`. Uses verified Intent #2 from original `Gboard_Dev` (`:settings:fragment_args_key`, `:settings:show_fragment`, `:android:show_fragment`, `gboard_hub_open_developer_options = true`).
- **Fixed Boolean editing inside `Edit flag` dialog (`GboardAccessibilityService.kt`):** Toggles the `CheckBox` directly for boolean flags instead of trying `ACTION_SET_TEXT` on the read-only `EditText`, and adds a self-healing pulse timer so debounced events never stall execution.
- **Live Capability Refresh (`MainViewModel.kt`):** Re-checks Accessibility and Shizuku connection status when opening the Apply confirmation modal.
- **Verified End-to-End on Pixel 11 Pro XL:** Both setting (`OVERRIDE=false`) and clearing (`Clear override` rollback) verified live via `FlagManager (V5)` in ~1–2 seconds with automatic Shizuku restart and return to app.

## v2.2.0 — Public Release (2026-12-21)

- **Fixed Non-Root Auto-Apply Engine (`GboardLauncher` + `GboardAccessibilityService`):** Uses exact `ENTER_PREF_HEADER` / `FRAGMENT_HEADER_PREFERENCE_KEY` extras with `FLAG_ACTIVITY_CLEAR_TASK`, navigates into `Flag Editor`, automates the `Edit flag` dialog (`CheckBox` / `EditText` + `android:id/button1`), `Clear override`, and `Clear all overrides`, then restarts Gboard via Shizuku.
- **Installed Gboard Metadata & Colored Channel Badges:** Displays Gboard version and color-coded status badge (`RELEASE`, `BETA`, `ALPHA`, `CANARY`, `OTHER`) in the app header and a full info card (version, build code, install source, process name) on the Diff tab.
- **Material 3 Expressive Search FAB & Smart Sorting:** Floating bottom-right Search button (Google Keep / Messages style) distinct from the Keyboard Playground, with `Name + Description` vs `Flag name only` toggle and automatic alphabetical sorting with modified/overridden flags pinned to the top.
- **Draggable Expressive Fast Scroller:** Interactive right-edge scrollbar with spring thumb enlargement and floating letter/override index bubble across all 2,100+ flags.
- **In-App Language Picker & Service Connection Indicators:** Native Android 13+ `LocaleManager` switcher (`System / Русский / English`) and live `Connected / Not connected` status badges for Accessibility and Shizuku in Settings.
- **Google Safe-Zone Minimal Icons (`Dev Prompt >_` & `Tweak Sliders`):** Refined optical padding (`34..74` safe zone) and softer pastel cobalt-periwinkle contrast matching Google's Pixel app icons in Light, Dark, and Monochrome.
- **Live Non-Root `FlagManager (V5)` Reader + Time Machine + R8 Optimization (`2.5 MB`):** 11× APK size reduction (28 MB → 2.5 MB signed R8 release APK).
