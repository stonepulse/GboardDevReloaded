<div align="center">
  <img src="docs/assets/icon_app.png" width="128" height="128" alt="Gboard Dev Reloaded Icon" />

  <h1>Gboard Dev Reloaded</h1>

  <p>
    <strong>Недеструктивный non-root твикер живых флагов Gboard (FlagManager V5), система откатов Time Machine и каталог с OTA-базой в дизайне Material 3 Expressive (Android 13–18 / Google Pixel)</strong>
  </p>

  <p>
    <a href="README.md"><strong>Read in English</strong></a>
    &nbsp;•&nbsp;
    <a href="https://github.com/stonepulse/GboardDevReloaded/releases/latest"><strong>Скачать APK (Releases)</strong></a>
    &nbsp;•&nbsp;
    <a href="https://github.com/stonepulse/gboard-flags-db"><strong>OTA-база флагов</strong></a>
  </p>

  <p>
    <img src="https://img.shields.io/badge/Android-13%20–%2018%20(API%2032–37)-3B76F6?style=flat-square&logo=android&logoColor=white" alt="Android 13-18" />
    <img src="https://img.shields.io/badge/Design-Material%203%20Expressive-68A9FF?style=flat-square" alt="Material 3 Expressive" />
    <img src="https://img.shields.io/badge/Kotlin-2.1.20%20%7C%20Compose-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin Compose" />
    <img src="https://img.shields.io/badge/Режим-100%25%20Без%20Root%20(Shizuku%20%2B%20A11y)-0F9D58?style=flat-square" alt="Без Root" />
    <a href="https://github.com/stonepulse/GboardDevReloaded/releases/latest"><img src="https://img.shields.io/badge/Release%20APK-2.5%20MB%20(R8)-1E8E3E?style=flat-square" alt="Release APK 2.5 MB" /></a>
  </p>
</div>

---

> **О проекте:**
> Этот проект создавался прежде всего для себя и для тех, кто ценит целостность системы без root, но хочет недеструктивно наладить работу, улучшить внешний вид и активировать функции, которые по неочевидным причинам пока не включены, хотя уже присутствуют в самом используемом приложении на любом смартфоне — клавиатуре **Gboard**.
>
> **About this project:**
> This app was created first and foremost for personal use — and for anyone who values full system integrity without root, yet wants to non-destructively fine-tune behavior, refine the visual appearance, and unlock features that are already built into the most-used app on a smartphone — **Gboard** — but remain inactive for unclear reasons.

---

Разработано и проверено на **Google Pixel 11 Pro XL (Android 18 Beta, Gboard `18.8.4 beta`)**. Приложение за ~120 мс без Root считывает через Shizuku **все 2 100+ живых флагов Gboard** со слоями `ACTIVE`, `OVERRIDE`, `PHENOTYPE` и `DEFAULT`, проверяет зависимости, сохраняет автоматические точки возврата **Time Machine** перед каждым изменением и оформлено в стиле **Material 3 Expressive** со шрифтом `Google Sans Flex` и полной локализацией **RU / EN**.

---

## Скриншоты (Google Pixel 11 Pro XL)

<table>
  <tr>
    <td align="center" width="33%">
      <img src="docs/assets/screen_overridden.png" width="240" alt="Живые флаги и подсветка активных Override" />
      <br />
      <sub><b>Живой каталог флагов</b><br />Все 2 100+ флагов, активные Override и уровни риска</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/assets/screen_detail.png" width="240" alt="Слои значений флага (ACTIVE, OVERRIDE, PHENOTYPE, DEFAULT)" />
      <br />
      <sub><b>Слои значений и пресеты</b><br />ACTIVE / OVERRIDE / PHENOTYPE / DEFAULT + быстрые значения</sub>
    </td>
    <td align="center" width="34%">
      <img src="docs/assets/screen_popular.png" width="240" alt="Популярные скрытые функции" />
      <br />
      <sub><b>Популярные скрытые фичи</b><br />Готовые рецепты (Belka UI, Google Sans Flex, Трекпад)</sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="33%">
      <img src="docs/assets/screen_flags.png" width="240" alt="Тёмная тема, плашка BETA, кнопка поиска FAB и fast-scroller" />
      <br />
      <sub><b>Тёмная тема — Поиск FAB и Fast Scroller</b><br />Версия Gboard BETA в шапке, сортировка Override и полоса прокрутки</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/assets/screen_diff.png" width="240" alt="Информация об установленном Gboard и сравнение версий" />
      <br />
      <sub><b>Сборка Gboard и Diff версий</b><br />Версия, канал, номер сборки, источник, процесс и Watchlist</sub>
    </td>
    <td align="center" width="34%">
      <img src="docs/assets/screen_settings.png" width="240" alt="Настройки, статус служб, выбор языка и переключатель иконки" />
      <br />
      <sub><b>Настройки, язык и статус служб</b><br />Индикация Shizuku/Accessibility, RU/EN, иконки и OTA-база</sub>
    </td>
  </tr>
</table>

---

## Ключевые возможности и преимущества

- **Живое чтение `FlagManager (V5)` без Root (~120 мс через Shizuku):** при каждом открытии приложение считывает все **2 100+ флагов** работающего Gboard и показывает реальную таблицу слоёв: `ACTIVE (действует сейчас)`, `OVERRIDE (ручной)` с кнопкой сброса оверрайда, `PHENOTYPE (сервер Google)`, `DEFAULT (в коде APK)` и `SYSTEM / OEM`.
- **Транзакционная очередь и верхняя кнопка статуса:** изменения собираются в очередь с цветовой индикацией до применения (`Применить (N)`) и после применения (`Применено`) и окном ревью со списком всех правок и способом применения.
- **Time Machine и защищённый сброс на Default:** перед каждым применением автоматически снимается слепок всех текущих `OVERRIDE`. Откат к любой точке вычисляет минимальную дельту изменений, а полный сброс всех флагов на заводские значения защищён двухэтапным подтверждением с авто-бэкапом.
- **Встроенное авто-применение без Root:** опциональная служба `AccessibilityService` автоматически управляет `Flag Editor` Gboard (`Edit`, ввод значений, удаление `OVERRIDE`, `Clear all overrides`), перезапускает клавиатуру через Shizuku и возвращает обратно в приложение.
- **Двухслойная база знаний с OTA ([stonepulse/gboard-flags-db](https://github.com/stonepulse/gboard-flags-db)):** встроенная оффлайн-база на 2 124 флага в 8 разделах (*Трекпад и курсор*, *Writing Tools и AI*, *Rambler и голос*, *Темы, клавиши и вид*, *Ввод и автоисправление*, *Эмодзи и буфер*, *Эксперименты*, *Система*), кликабельная перелинковка зависимостей, личные заметки и обновление по сети с `ETag`.
- **Умный поиск, Fast Scroller и Diff версий:** плавающая кнопка поиска FAB (по названию или названию + описанию), автоматическая сортировка изменённых флагов наверх по алфавиту, перетаскиваемая полоса прокрутки с пузырём-индексом, полная карточка сборки Gboard (`BETA / RELEASE / ALPHA`), сравнение версий и Watchlist.
- **Material 3 Expressive и размер `2.5 МБ`:** вариативный шрифт Pixel `Google Sans Flex`, семантическая цветовая дифференциация (`Безопасно` / `Осторожно` / `Опасно`, `Verified` / `Auto`, цветные `Quick Presets`), нативный выбор языка (`Системный / Русский / English`) и две минимал-иконки (`Dev Prompt >_` и `Tweak Sliders`) с Light/Dark палитрой в компактном R8-APK весом **2.5 МБ**.

---

## Дисклеймер

Все изменения экспериментальных флагов Gboard выполняются на ваш страх и риск. Перед каждым применением Time Machine автоматически сохраняет точку отката.
