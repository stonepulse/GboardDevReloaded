<div align="center">
  <img src="docs/assets/icon_app.png" width="128" height="128" alt="Gboard Dev Reloaded Icon" />

  <h1>Gboard Dev Reloaded</h1>

  <p>
    <strong>Non-root live Gboard FlagManager V5 tweaker, Time Machine snapshot manager &amp; Material 3 Expressive flag explorer for Android 13–18 (Google Pixel)</strong>
  </p>

  <p>
    <a href="README.ru.md">🇷🇺 <strong>Читать на русском</strong></a>
    &nbsp;•&nbsp;
    <a href="https://github.com/stonepulse/GboardDevReloaded/releases/latest">📦 <strong>Download APK (Releases)</strong></a>
    &nbsp;•&nbsp;
    <a href="https://github.com/stonepulse/gboard-flags-db">🗂️ <strong>OTA Flags Database</strong></a>
    &nbsp;•&nbsp;
    <a href="#-key-features--advantages">Features</a>
    &nbsp;•&nbsp;
    <a href="#-build--install">Build &amp; Install</a>
  </p>

  <p>
    <img src="https://img.shields.io/badge/Android-13%20–%2018%20(API%2032–37)-3B76F6?style=flat-square&logo=android&logoColor=white" alt="Android 13-18" />
    <img src="https://img.shields.io/badge/Design-Material%203%20Expressive-68A9FF?style=flat-square" alt="Material 3 Expressive" />
    <img src="https://img.shields.io/badge/Kotlin-2.1.20%20%7C%20Compose-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin Compose" />
    <img src="https://img.shields.io/badge/Mode-100%25%20Non--Root%20(Shizuku%20%2B%20A11y)-0F9D58?style=flat-square" alt="Non-Root" />
    <a href="https://github.com/stonepulse/GboardDevReloaded/releases/latest"><img src="https://img.shields.io/badge/Release%20APK-2.5%20MB%20(R8)-1E8E3E?style=flat-square" alt="Release APK 2.5 MB" /></a>
  </p>
</div>

---

> **Re-engineered replacement for the classic 1-activity `Gboard Dev` shortcut**, built and verified on **Google Pixel 11 Pro XL (Android 18 Beta, Gboard `18.8.4 beta`)**. Reads **all 2,124 live Gboard flags** (`ACTIVE`, `OVERRIDE`, `PHENOTYPE`, `DEFAULT`, `SYSTEM_SETTING`, `OEM`) in ~120 ms via Shizuku without root, provides curated presets with cross-linked dependencies, automatic **Time Machine** pre-apply snapshots with 1-tap delta rollback, and a full **Material 3 Expressive** interface with native Pixel `Google Sans Flex` typography in **English &amp; Russian**.

---

## ✨ Visual Preview

<table>
  <tr>
    <td align="center" width="33%">
      <img src="docs/assets/screen_overridden.png" width="240" alt="Live Shizuku Flag Explorer & Semantic Color Coding" />
      <br />
      <sub><b>Live Flag Explorer</b><br />All 2,124 live flags, active overrides &amp; risk badges</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/assets/screen_detail.png" width="240" alt="Live Flag Value Layers (ACTIVE, OVERRIDE, PHENOTYPE, DEFAULT)" />
      <br />
      <sub><b>Live Flag Layers &amp; Presets</b><br />ACTIVE / OVERRIDE / PHENOTYPE / DEFAULT + Quick Presets</sub>
    </td>
    <td align="center" width="34%">
      <img src="docs/assets/screen_popular.png" width="240" alt="Popular Hidden Features & Verified Recipes" />
      <br />
      <sub><b>Popular Hidden Features</b><br />1-tap verified presets (Belka UI, Trackpad, Writing Tools)</sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="33%">
      <img src="docs/assets/screen_time_machine.png" width="240" alt="Time Machine Snapshots & Protected Reset to Default" />
      <br />
      <sub><b>Time Machine &amp; Factory Reset</b><br />Auto pre-apply snapshots, delta rollback &amp; 2-step reset</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/assets/screen_flags.png" width="240" alt="Dark Mode Flag Explorer with BETA Badge, Search FAB & Draggable Fast Scroller" />
      <br />
      <sub><b>Dark Mode • Search FAB &amp; Fast Scroller</b><br />Gboard BETA header badge, sorted overrides &amp; draggable thumb</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/assets/screen_diff.png" width="240" alt="Installed Gboard Metadata & Version Comparison" />
      <br />
      <sub><b>Gboard Build Info &amp; Version Diff</b><br />Version, channel badge, build code, source &amp; watchlist</sub>
    </td>
    <td align="center" width="34%">
      <img src="docs/assets/screen_settings.png" width="240" alt="Non-Root Settings, Service Status, Language Picker & Dual Minimal Icons" />
      <br />
      <sub><b>Settings, Language &amp; Service Status</b><br />Connected badges, RU/EN picker, icon switcher &amp; OTA sync</sub>
    </td>
  </tr>
</table>

---

## 🚀 Key Features &amp; Advantages

- **Live Non-Root `FlagManager (V5)` Reader (~120 ms via Shizuku):** Reads **100% of registered Gboard flags (2,124+)** and every live priority layer (`ACTIVE / finalValue`, `OVERRIDE`, `PHENOTYPE`, `DEFAULT`, `SYSTEM_SETTING`, `OEM`) on startup without root or UI flicker, with automatic offline fallback.
- **Transactional Staging Queue &amp; Top Status Pill:** Stage multiple flag edits, preset packs, or `🗑️ Clear OVERRIDE` actions, review the full summary &amp; execution method in a confirmation modal, and see clear color-coded status before (`Apply (N)`) and after (`✓ Applied`) execution.
- **Time Machine Snapshots &amp; Protected Reset to Default:** Automatically captures a full snapshot of all active `OVERRIDE`s right before applying any change. Roll back to any point in time via minimal delta computation, export JSON profiles, or reset all overrides to factory defaults behind a 2-step anti-accidental confirmation guard.
- **In-App Non-Root Auto-Apply (`FlagEditorFragment` Automation):** Optional `AccessibilityService` automates Gboard's `FlagEditorFragment` (`Edit`, boolean/value dialogs, `OVERRIDE` trash deletion, `Clear all overrides`), restarts Gboard via Shizuku (`am force-stop`), and returns directly to the app.
- **Curated + OTA Knowledge Base ([stonepulse/gboard-flags-db](https://github.com/stonepulse/gboard-flags-db)):** Offline-first database covering all 2,124 flags across 8 categories (*Trackpad &amp; Cursor*, *Writing Tools &amp; AI*, *Rambler &amp; Voice*, *Themes, Keys &amp; UI*, *Typing &amp; Autocorrect*, *Emoji &amp; Clipboard*, *Experiments*, *System &amp; Telemetry*) with cross-linked dependency chips, personal local notes, and `ETag`-cached GitHub OTA updates.
- **Version Diff &amp; Prefix Watchlist:** Automatically snapshots flag tables per Gboard `versionCode`, highlights added/removed/changed defaults across Gboard beta updates, and sends local notifications when watched prefixes (`free_cursor_`, `writing_tools_`, etc.) change.
- **Material 3 Expressive &amp; Ultra-Compact Build (`2.5 MB`):** Dynamic Material You palette, semantic risk/override color coding (`Safe` / `Caution` / `Risky`, `Verified` / `Auto`), native Pixel `/product/fonts/GoogleSansFlex-Regular.ttf` variable typography, switchable Light/Dark minimal icons (`Dev Prompt >_` &amp; `Tweak Sliders`), and full **EN / RU** localization in a **2.5 MB** R8-minified APK.

---

## 🛠️ Build &amp; Install

```bash
./gradlew assembleRelease
adb install -r app/build/outputs/apk/release/app-release.apk
```

### Recommended Non-Root Setup on Pixel
1. Start **Shizuku** and grant permission in **Settings → Shizuku Live Reader &amp; Restart** (enables instant live reading of all 2,124 flags + 1-tap Gboard restart).
2. *(Optional)* Enable **Gboard Dev Reloaded Auto-Apply** in **Settings → Auto-Apply (Non-Root)** for hands-free batch flag application and Time Machine delta restores.

---

## ⚠️ Disclaimer

All Gboard experimental flag modifications are performed at your own risk. Time Machine automatically creates a restore snapshot before every apply operation so you can revert to a working state or clear all overrides at any time.
