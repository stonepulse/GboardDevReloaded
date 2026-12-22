<div align="center">
  <img src="docs/assets/icon_app.png" width="128" height="128" alt="Gboard Dev Reloaded Icon" />

  <h1>Gboard Dev Reloaded</h1>

  <p>
    <strong>Недеструктивный non-root твикер живых флагов Gboard (FlagManager V5), турбо-движок (~220–305 мс), Time Machine и дизайн Material 3 Expressive (Android 12L–18 / Google Pixel)</strong>
  </p>

  <p>
    <a href="README.md"><strong>Read in English</strong></a>
    &nbsp;•&nbsp;
    <a href="https://github.com/stonepulse/GboardDevReloaded/releases/latest"><strong>Скачать APK (Releases)</strong></a>
    &nbsp;•&nbsp;
    <a href="https://github.com/stonepulse/gboard-flags-db"><strong>OTA-база флагов</strong></a>
  </p>

  <p>
    <img src="https://img.shields.io/badge/Android-12L%20–%2018%20(API%2032–37)-3B76F6?style=flat-square&logo=android&logoColor=white" alt="Android 12L-18" />
    <img src="https://img.shields.io/badge/Design-Material%203%20Expressive-68A9FF?style=flat-square" alt="Material 3 Expressive" />
    <img src="https://img.shields.io/badge/Kotlin-2.1.20%20%7C%20Compose-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin Compose" />
    <img src="https://img.shields.io/badge/Режим-100%25%20Без%20Root%20(Shizuku%20%2B%20A11y)-0F9D58?style=flat-square" alt="Без Root" />
    <a href="https://github.com/stonepulse/GboardDevReloaded/releases/latest"><img src="https://img.shields.io/badge/Release%20APK-2.7%20MB%20(R8)-1E8E3E?style=flat-square" alt="Release APK 2.7 MB" /></a>
  </p>
</div>

---

> **О проекте:**
> Этот проект создавался прежде всего для себя и для тех, кто ценит целостность системы без root, но хочет недеструктивно наладить работу, улучшить внешний вид и активировать функции, которые по неочевидным причинам пока не включены, хотя уже присутствуют в самом используемом приложении на любом смартфоне — клавиатуре **Gboard**.
>
> **About this project:**
> This app was created first and foremost for personal use — and for anyone who values full system integrity without root, yet wants to non-destructively fine-tune behavior, refine the visual appearance, and unlock features that are already built into the most-used app on a smartphone — **Gboard** — but remain inactive for unclear reasons.

---

Разработано и проверено на **Google Pixel 11 Pro XL (Android 18 Beta, Gboard `18.8.4 beta`)**. Приложение за ~120 мс без Root считывает через Shizuku **все 2 100+ живых флагов Gboard** со слоями `ACTIVE`, `OVERRIDE`, `PHENOTYPE` и `DEFAULT`, применяет изменения за **~220–305 мс на флаг** через прямой вход в `FlagEditorFragment` под нативной непрозрачной шторкой `TYPE_ACCESSIBILITY_OVERLAY`, сохраняет автоматические снимки **Time Machine** с выбором кратчайшего маршрута отката и выполнено в **Material 3 Expressive (`material3:1.5.0-alpha18`)** с вариативным шрифтом `Google Sans Flex` и полной локализацией **RU / EN**.

---

## Скриншоты (English UI — Google Pixel 11 Pro XL)

<table>
  <tr>
    <td align="center" width="33%">
      <img src="docs/assets/screen_flags.png" width="240" alt="Каталог флагов с парящим доком, морфинг-чипами и SplitButton" />
      <br />
      <sub><b>Живой каталог флагов (M3 Expressive)</b><br />Полные переносимые имена, морфинг-чипы, SplitButton и парящий док</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/assets/screen_detail.png" width="240" alt="Цветная Hero-карточка флага, сгруппированные слои и главная CTA-кнопка" />
      <br />
      <sub><b>Открытая карточка флага и слои</b><br />Hero-шапка в цвет статуса, сгруппированные слои и морфинг-пресеты</sub>
    </td>
    <td align="center" width="34%">
      <img src="docs/assets/screen_popular.png" width="240" alt="Популярные скрытые функции" />
      <br />
      <sub><b>Популярные скрытые фичи</b><br />Готовые рецепты (Belka UI, Google Sans Flex, Трекпад)</sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="33%">
      <img src="docs/assets/screen_time_machine.png" width="240" alt="Time Machine и защищённый сброс на Default" />
      <br />
      <sub><b>Time Machine и умный откат</b><br />Авто-снимки, кратчайший маршрут и защита полного сброса</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/assets/screen_diff.png" width="240" alt="Информация об установленном Gboard и сравнение версий" />
      <br />
      <sub><b>Сборка Gboard и Diff версий</b><br />Версия, канал, номер сборки, источник, процесс и Watchlist</sub>
    </td>
    <td align="center" width="34%">
      <img src="docs/assets/screen_settings.png" width="240" alt="Сгруппированные настройки, переключатели языка и иконки" />
      <br />
      <sub><b>Групповые настройки и службы</b><br />Индикация Shizuku/Accessibility, ConnectedButtonGroup и OTA</sub>
    </td>
  </tr>
</table>

---

## Ключевые возможности и преимущества

- **Живое чтение `FlagManager (V5)` без Root (~120 мс через Shizuku):** считывает все **2 100+ флагов** работающего Gboard с реальными слоями (`ACTIVE`, `OVERRIDE`, `PHENOTYPE`, `DEFAULT`, `SYSTEM / OEM`), pull-to-refresh с M3E `ContainedLoadingIndicator` и оффлайн-режимом.
- **Турбо-движок применения (~220–305 мс на флаг) + бесшовная шторка:** прямой запуск `FlagEditorFragment` (~99 мс), точный regex-поиск `^flagId$`, событийный автомат без искусственных задержек, структурные языконезависимые селекторы, мгновенный `Clear all overrides` и лёгкая pure-View шторка `TYPE_ACCESSIBILITY_OVERLAY` в цветах Material You.
- **Time Machine и планировщик кратчайшего пути:** автоматический снимок перед каждым применением. При откате автоматически выбирается самый быстрый маршрут — точечная дельта (`DELTA`) или один сброс + накатка целевых флагов (`CLEAR_ALL_AND_REPLAY`) — с оценкой времени и автопроверкой через Shizuku. Полный сброс защищён двухэтапным подтверждением.
- **Настоящий Material 3 Expressive (`material3:1.5.0-alpha18`):** `MaterialExpressiveTheme`, `MotionScheme.expressive()` (точные пружины Spatial и Effects), морфинг-чипы `ExpressiveMorphChip`, связанные группы `ConnectedMorphButtonGroup`, парящий док `ExpressiveFloatingNavDock`, составная кнопка `ExpressiveActionSplitButton`, сгруппированные карточки (`24dp` / `4dp`), выделенные главные кнопки действий `ExpressiveHeroActionButton`, `Google Sans Flex` с `grade = -25` в тёмной теме и Predictive Back.
- **База знаний с OTA ([stonepulse/gboard-flags-db](https://github.com/stonepulse/gboard-flags-db)):** встроенная база на 2 124+ флага в 8 разделах с перелинковкой зависимостей, личными заметками и `ETag`-обновлением по сети.
- **Совместимость Android 12L–18 (`2.7 МБ`):** `minSdk = 32` (**Android 12L+**). Динамические цвета Material You работают на всех поддерживаемых версиях; переключение языка внутри приложения — с Android 13+ (на 12L используется системный язык); Predictive Back — с Android 14+; вне Pixel шрифт плавно откатывается на системный sans-serif.

---

## Дисклеймер

Все изменения экспериментальных флагов Gboard выполняются на ваш страх и риск. Перед каждым применением Time Machine автоматически сохраняет точку отката.
