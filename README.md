<div align="center">
  <img src="docs/assets/icon_app.png" width="128" height="128" alt="Gboard Dev Reloaded Icon" />

  <h1>Gboard Dev Reloaded</h1>

  <p>
    <strong>Non-root live Gboard FlagManager V5 tweaker, Turbo FlagEditor engine (~220–305 ms), Time Machine snapshots &amp; Material 3 Expressive flag explorer for Android 12L–18 (Google Pixel)</strong>
  </p>

  <p>
    <a href="README.ru.md"><strong>Читать на русском</strong></a>
    &nbsp;•&nbsp;
    <a href="https://github.com/stonepulse/GboardDevReloaded/releases/latest"><strong>Download APK (Releases)</strong></a>
    &nbsp;•&nbsp;
    <a href="https://github.com/stonepulse/gboard-flags-db"><strong>OTA Flags Database</strong></a>
    &nbsp;•&nbsp;
    <a href="#key-features--advantages">Features</a>
    &nbsp;•&nbsp;
    <a href="#build--install">Build &amp; Install</a>
  </p>

  <p>
    <img src="https://img.shields.io/badge/Android-12L%20–%2018%20(API%2032–37)-3B76F6?style=flat-square&logo=android&logoColor=white" alt="Android 12L-18" />
    <img src="https://img.shields.io/badge/Design-Material%203%20Expressive-68A9FF?style=flat-square" alt="Material 3 Expressive" />
    <img src="https://img.shields.io/badge/Kotlin-2.1.20%20%7C%20Compose-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin Compose" />
    <img src="https://img.shields.io/badge/Mode-100%25%20Non--Root%20(Shizuku%20%2B%20A11y)-0F9D58?style=flat-square" alt="Non-Root" />
    <a href="https://github.com/stonepulse/GboardDevReloaded/releases/latest"><img src="https://img.shields.io/badge/Release%20APK-2.7%20MB%20(R8)-1E8E3E?style=flat-square" alt="Release APK 2.7 MB" /></a>
  </p>
</div>

---

> **About this project:**
> This app was created first and foremost for personal use — and for anyone who values full system integrity without root, yet wants to non-destructively fine-tune behavior, refine the visual appearance, and unlock features that are already built into the most-used app on a smartphone — **Gboard** — but remain inactive for unclear reasons.
>
> **О проекте:**
> Этот проект создавался прежде всего для себя и для тех, кто ценит целостность системы без root, но хочет недеструктивно наладить работу, улучшить внешний вид и активировать функции, которые по неочевидным причинам пока не включены, хотя уже присутствуют в самом используемом приложении на любом смартфоне — клавиатуре **Gboard**.

---

Built and verified on **Google Pixel 11 Pro XL (Android 18 Beta, Gboard `18.8.4 beta`)**. Gboard Dev Reloaded reads **all 2,100+ live Gboard flags** (`ACTIVE`, `OVERRIDE`, `PHENOTYPE`, `DEFAULT`, `SYSTEM_SETTING`, `OEM`) in ~120 ms via Shizuku without root, applies changes through a **zero-debounce direct `FlagEditorFragment` turbo engine (~220–305 ms per flag)** behind a seamless native **Material You `TYPE_ACCESSIBILITY_OVERLAY` progress curtain**, provides automatic **Time Machine** snapshots with shortest-path rollback planning, and features an authentic **Material 3 Expressive (`material3:1.5.0-alpha18`)** UI with native Pixel `Google Sans Flex` variable typography in **English &amp; Russian**.

---

## Visual Preview (English UI — Google Pixel 11 Pro XL)

<table>
  <tr>
    <td align="center" width="33%">
      <img src="docs/assets/screen_flags.png" width="240" alt="Live Flag Explorer with M3 Expressive Floating Dock, Morphing Chips and SplitButton" />
      <br />
      <sub><b>Live Flag Explorer (M3 Expressive)</b><br />Full wrapped flag names, morphing chips, SplitButton &amp; floating dock</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/assets/screen_detail.png" width="240" alt="Color-matched Flag Detail Hero Card, Grouped Value Layers and Hero CTA" />
      <br />
      <sub><b>Flag Detail Hero Card &amp; Layers</b><br />Tonal header, grouped live layers, morphing presets &amp; hero CTA</sub>
    </td>
    <td align="center" width="34%">
      <img src="docs/assets/screen_popular.png" width="240" alt="Popular Hidden Features and Verified Recipes" />
      <br />
      <sub><b>Popular Hidden Features</b><br />One-tap verified presets (Belka UI, Trackpad, Writing Tools)</sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="33%">
      <img src="docs/assets/screen_time_machine.png" width="240" alt="Time Machine Snapshots and Protected Reset All Overrides" />
      <br />
      <sub><b>Time Machine &amp; Smart Rollback</b><br />Auto pre-apply snapshots, shortest-path restore &amp; Reset All guard</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/assets/screen_diff.png" width="240" alt="Installed Gboard Metadata and Version Comparison" />
      <br />
      <sub><b>Gboard Build Info &amp; Version Diff</b><br />Version, channel badge, build code, source &amp; watchlist</sub>
    </td>
    <td align="center" width="34%">
      <img src="docs/assets/screen_settings.png" width="240" alt="Grouped Expressive Settings, Connected Button Groups and Service Status" />
      <br />
      <sub><b>Grouped Settings &amp; Controls</b><br />Connected service badges, morphing Language/Icon groups &amp; OTA sync</sub>
    </td>
  </tr>
</table>

---

## Key Features &amp; Advantages

- **Live Non-Root `FlagManager (V5)` Reader (~120 ms via Shizuku):** Reads **100% of registered Gboard flags (2,100+)** and every live priority layer (`ACTIVE / finalValue`, `OVERRIDE`, `PHENOTYPE`, `DEFAULT`, `SYSTEM_SETTING`, `OEM`) on startup without root, with automatic offline fallback and pull-to-refresh (`ContainedLoadingIndicator`).
- **Turbo Non-Root Auto-Apply Engine (~220–305 ms/flag) + Seamless Overlay:** Direct `FlagEditorFragment` intent launch (~99 ms, skipping `Developer options`), exact regex filtering (`^flagId$`), zero-debounce event-driven state machine, language-independent structural selectors, instant `Clear all overrides`, and an ultra-lightweight pure-View opaque `TYPE_ACCESSIBILITY_OVERLAY` progress curtain styled with Material You dynamic colors.
- **Time Machine Snapshots &amp; Shortest-Path Planner:** Automatically captures a full snapshot of all active `OVERRIDE`s before every change. Restores automatically pick the fastest route — targeted delta (`DELTA`) vs one-click `Clear all overrides` + replay (`CLEAR_ALL_AND_REPLAY`) — with time estimate and automatic Shizuku `dumpsys` verification. Full factory reset is protected behind a 2-step confirmation guard.
- **Authentic Material 3 Expressive (`material3:1.5.0-alpha18`):** Built on exact published M3E tokens — `MaterialExpressiveTheme`, `MotionScheme.expressive()` (bouncing spatial springs vs non-overshooting effects springs), shape-morphing `ExpressiveMorphChip` and `ConnectedMorphButtonGroup`, `ExpressiveFloatingNavDock`, TopAppBar `ExpressiveActionSplitButton`, grouped tonal card stacks (`24dp` outer / `4dp` inner), high-emphasis `ExpressiveHeroActionButton` CTAs, `Google Sans Flex` with dark-mode optical `grade = -25`, and Android 14+ Predictive Back.
- **Curated + OTA Knowledge Base ([stonepulse/gboard-flags-db](https://github.com/stonepulse/gboard-flags-db)):** Offline-first database covering 2,124+ flags across 8 categories (*Trackpad &amp; Cursor*, *Writing Tools &amp; AI*, *Rambler &amp; Voice*, *Themes, Keys &amp; UI*, *Typing &amp; Autocorrect*, *Emoji &amp; Clipboard*, *Experiments*, *System &amp; Telemetry*) with cross-linked dependency chips, local notes, and `ETag`-cached GitHub OTA sync.
- **Android 12L–18 Compatibility (`2.7 MB` R8 APK):** Requires **Android 12L (API 32) or newer** (verified on Android 18 Beta). Dynamic Material You colors work on all supported versions; in-app `LocaleManager` language switching uses Android 13+ (API 33+, falling back to system locale on 12L); Predictive Back activates on Android 14+ (API 34+); non-Pixel devices fall back gracefully from `Google Sans Flex` to system sans-serif.

---

## Build &amp; Install

```bash
./gradlew assembleRelease
adb install -r app/build/outputs/apk/release/app-release.apk
```

### Recommended Non-Root Setup on Pixel
1. Start **Shizuku** and grant permission in **Settings -> Shizuku Live Reader &amp; Restart** (enables instant live reading of all 2,100+ flags + automatic Gboard restart &amp; verification).
2. *(Optional)* Enable **Gboard Dev Reloaded Auto-Apply** in **Settings -> Auto-Apply (Non-Root)** for seamless overlay-masked batch flag edits and Time Machine restores.

---

## Disclaimer

All Gboard experimental flag modifications are performed at your own risk. Time Machine automatically creates a restore snapshot before every apply operation so you can revert to a working state or clear all overrides at any time.
