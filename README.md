<div align="center">
  <img src="docs/assets/icon_app.png" width="128" height="128" alt="Gboard Dev Reloaded Icon" />

  <h1>Gboard Dev Reloaded</h1>

  <p>
    <strong>A non-root Gboard flag manager with readable descriptions, safe rollback, and Material 3 Expressive design for Android 12L and newer</strong>
  </p>

  <p>
    <a href="README.ru.md"><strong>Читать на русском</strong></a>
    &nbsp;•&nbsp;
    <a href="https://github.com/stonepulse/GboardDevReloaded/releases/latest"><strong>Download APK</strong></a>
    &nbsp;•&nbsp;
    <a href="https://github.com/stonepulse/gboard-flags-db"><strong>Flags Database</strong></a>
    &nbsp;•&nbsp;
    <a href="#advantages">Advantages</a>
    &nbsp;•&nbsp;
    <a href="#setup">Setup</a>
  </p>

  <p>
    <img src="https://img.shields.io/badge/Android-12L%2B-3B76F6?style=flat-square&logo=android&logoColor=white" alt="Android 12L+" />
    <img src="https://img.shields.io/badge/Design-Material%203%20Expressive-68A9FF?style=flat-square" alt="Material 3 Expressive" />
    <img src="https://img.shields.io/badge/Root-Not%20Required-0F9D58?style=flat-square" alt="No Root" />
    <a href="https://github.com/stonepulse/GboardDevReloaded/releases/latest"><img src="https://img.shields.io/badge/APK-~2.8%20MB-1E8E3E?style=flat-square" alt="APK ~2.8 MB" /></a>
  </p>
</div>

---

> **About this project:**
> This app was created first and foremost for personal use — and for anyone who values full system integrity without root, yet wants to non-destructively fine-tune behavior, refine the appearance, and enable features that are already built into **Gboard** but remain inactive.
>
> **О проекте:**
> Этот проект создавался прежде всего для себя и для тех, кто ценит целостность системы без root, но хочет недеструктивно наладить работу, улучшить внешний вид и включить функции, которые уже присутствуют в **Gboard**, но по разным причинам остаются неактивными.

---

## Preview

<table>
  <tr>
    <td align="center" width="33%">
      <img src="docs/assets/screen_flags.png" width="240" alt="Flag list" />
      <br />
      <sub><b>Flag Explorer</b><br />Readable flag names, filters, categories, and smooth fast-scrolling</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/assets/screen_detail.png" width="240" alt="Flag details" />
      <br />
      <sub><b>Flag Details &amp; Presets</b><br />Active values, quick choices, dependencies, and personal notes</sub>
    </td>
    <td align="center" width="34%">
      <img src="docs/assets/screen_popular.png" width="240" alt="Popular features" />
      <br />
      <sub><b>Popular Features</b><br />Phone-ready sets of related options</sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="33%">
      <img src="docs/assets/screen_time_machine.png" width="240" alt="Time Machine backups" />
      <br />
      <sub><b>Time Machine</b><br />Automatic backups, one-tap rollback, and full reset</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/assets/screen_diff.png" width="240" alt="Version comparison" />
      <br />
      <sub><b>Version Comparison</b><br />Installed Gboard info and watchlist</sub>
    </td>
    <td align="center" width="34%">
      <img src="docs/assets/screen_settings.png" width="240" alt="App settings" />
      <br />
      <sub><b>Settings</b><br />Language, icons, profile import, and database updates</sub>
    </td>
  </tr>
</table>

---

## App Icons

Choose between two styles and switch between **Auto** (follows system day/night theme and themed icons), **Light**, or **Dark** with fixed high contrast. Changes apply cleanly when you leave the app.

<table>
  <tr>
    <td align="center" width="25%">
      <img src="docs/assets/icon_dev_light.png" width="96" height="96" alt="Dev Prompt Light" />
      <br />
      <sub><b>Dev Prompt</b><br />Light</sub>
    </td>
    <td align="center" width="25%">
      <img src="docs/assets/icon_dev_dark.png" width="96" height="96" alt="Dev Prompt Dark" />
      <br />
      <sub><b>Dev Prompt</b><br />Dark</sub>
    </td>
    <td align="center" width="25%">
      <img src="docs/assets/icon_minimal_light.png" width="96" height="96" alt="Tweak Sliders Light" />
      <br />
      <sub><b>Tweak Sliders</b><br />Light</sub>
    </td>
    <td align="center" width="25%">
      <img src="docs/assets/icon_minimal_dark.png" width="96" height="96" alt="Tweak Sliders Dark" />
      <br />
      <sub><b>Tweak Sliders</b><br />Dark</sub>
    </td>
  </tr>
</table>

---

## Advantages

- **No root required:** Keeps your stock Gboard and system untouched.
- **Clear descriptions and presets:** Flags are grouped into 8 categories with explanations, risk labels, linked dependencies, phone-ready feature sets, and automatic checks for incompatible options.
- **Smooth navigation:** Long flag lists scroll smoothly with a side scrollbar and full wrapping flag names.
- **Confirmed applying:** Queue changes, review them before running, watch a clear progress screen with a recent actions list, and get automatic confirmation that changes took effect without leaving Gboard settings open in the background. Hands-free applying stays off in the background and activates only while applying changes.
- **Safe rollback with Time Machine:** Saves a backup before every change so you can revert mistakes or return to defaults in a few taps.
- **Profile import and export:** Import and apply flag profiles from JSON or TXT files right in Settings, with a preview, compatibility warnings, and an automatic backup before applying.
- **Track Gboard updates:** See added and changed flags after updates, and keep a personal watchlist.
- **Updatable knowledge base:** Descriptions and categories stay available offline and can be updated from [gboard-flags-db](https://github.com/stonepulse/gboard-flags-db).
- **Modern backup and compact size:** Keeps your personal notes and snapshots across reinstalls/transfers using modern Android backup rules, with dynamic colors, English and Russian UI, and a compact APK (~2.8 MB).

---

## Setup

1. Download and install the APK from [Releases](https://github.com/stonepulse/GboardDevReloaded/releases/latest).
2. Open **Settings** inside the app and follow the connection status cards to enable reading active flags and optional hands-free applying.
3. Choose your preferred language and app icon style if needed.

*Note: On Android 12L the app follows the system language; in-app language switching is available starting from Android 13.*

---

## Disclaimer

All changes to experimental Gboard flags are made at your own risk. Time Machine saves a snapshot before applying changes so you can roll back or reset to defaults whenever needed.
