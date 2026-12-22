<div align="center">
  <img src="docs/assets/icon_app.png" width="128" height="128" alt="Gboard Dev Reloaded Icon" />

  <h1>Gboard Dev Reloaded</h1>

  <p>
    <strong>Недеструктивный менеджер флагов Gboard без root с описаниями, точками отката и дизайном Material 3 Expressive для Android 12L и выше</strong>
  </p>

  <p>
    <a href="README.md"><strong>Read in English</strong></a>
    &nbsp;•&nbsp;
    <a href="https://github.com/stonepulse/GboardDevReloaded/releases/latest"><strong>Скачать APK</strong></a>
    &nbsp;•&nbsp;
    <a href="https://github.com/stonepulse/gboard-flags-db"><strong>База описаний</strong></a>
    &nbsp;•&nbsp;
    <a href="#реальные-преимущества">Преимущества</a>
    &nbsp;•&nbsp;
    <a href="#настройка">Настройка</a>
  </p>

  <p>
    <img src="https://img.shields.io/badge/Android-12L%2B-3B76F6?style=flat-square&logo=android&logoColor=white" alt="Android 12L+" />
    <img src="https://img.shields.io/badge/Design-Material%203%20Expressive-68A9FF?style=flat-square" alt="Material 3 Expressive" />
    <img src="https://img.shields.io/badge/Root-Не%20нужен-0F9D58?style=flat-square" alt="Без Root" />
    <a href="https://github.com/stonepulse/GboardDevReloaded/releases/latest"><img src="https://img.shields.io/badge/APK-~2.7%20МБ-1E8E3E?style=flat-square" alt="APK ~2.7 МБ" /></a>
  </p>
</div>

---

> **О проекте:**
> Этот проект создавался прежде всего для себя и для тех, кто ценит целостность системы без root, но хочет недеструктивно наладить работу, улучшить внешний вид и включить функции, которые уже присутствуют в **Gboard**, но по разным причинам остаются неактивными.
>
> **About this project:**
> This app was created first and foremost for personal use — and for anyone who values full system integrity without root, yet wants to non-destructively fine-tune behavior, refine the appearance, and enable features that are already built into **Gboard** but remain inactive.

---

## Скриншоты

<table>
  <tr>
    <td align="center" width="33%">
      <img src="docs/assets/screen_flags.png" width="240" alt="Список флагов" />
      <br />
      <sub><b>Каталог флагов</b><br />Полные названия, фильтры и категории</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/assets/screen_detail.png" width="240" alt="Карточка флага" />
      <br />
      <sub><b>Карточка флага и пресеты</b><br />Текущие значения, быстрый выбор и заметки</sub>
    </td>
    <td align="center" width="34%">
      <img src="docs/assets/screen_popular.png" width="240" alt="Популярные функции" />
      <br />
      <sub><b>Популярные функции</b><br />Готовые наборы связанных настроек</sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="33%">
      <img src="docs/assets/screen_time_machine.png" width="240" alt="Резервные копии Time Machine" />
      <br />
      <sub><b>Time Machine</b><br />Снимки, откат и полный сброс</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/assets/screen_diff.png" width="240" alt="Сравнение версий" />
      <br />
      <sub><b>Сравнение версий</b><br />Сведения о Gboard и список отслеживания</sub>
    </td>
    <td align="center" width="34%">
      <img src="docs/assets/screen_settings.png" width="240" alt="Настройки приложения" />
      <br />
      <sub><b>Настройки</b><br />Статус подключений, язык, иконки и база</sub>
    </td>
  </tr>
</table>

---

## Реальные преимущества

- **Без root и изменений системы:** сохраняет оригинальный Gboard и целостность прошивки.
- **Понятные описания и пресеты:** флаги разбиты на 8 разделов с пояснениями, оценкой риска, связями между зависимыми параметрами и готовыми наборами настроек.
- **Безопасный откат (Time Machine):** перед каждым изменением автоматически создаётся точка возврата, чтобы можно было отменить правку или сбросить все изменения к значениям по умолчанию.
- **Пакетное применение из одного места:** можно собрать несколько изменений в очередь, проверить список перед запуском и применить их с наглядным индикатором прогресса, не открывая вручную скрытые меню клавиатуры.
- **Отслеживание обновлений Gboard:** показывает, какие флаги появились или изменились после обновления клавиатуры, и позволяет следить за нужными параметрами.
- **Обновляемая база знаний:** описания работают офлайн и обновляются по сети из [gboard-flags-db](https://github.com/stonepulse/gboard-flags-db).
- **Компактный интерфейс:** динамические цвета системы, русский и английский языки, две иконки на выбор и размер APK около 2.7 МБ.

---

## Настройка

1. Скачайте и установите APK из раздела [Releases](https://github.com/stonepulse/GboardDevReloaded/releases/latest).
2. Откройте вкладку **Настройки** и проверьте статус необходимых подключений для чтения активных флагов и автоматического применения изменений.
3. При необходимости выберите язык интерфейса и стиль иконки приложения.

*Примечание: на Android 12L используется системный язык; выбор языка внутри приложения доступен начиная с Android 13.*

---

## Дисклеймер

Все изменения экспериментальных флагов Gboard выполняются на ваш страх и риск. Перед каждым применением Time Machine сохраняет снимок состояния, чтобы при необходимости можно было вернуться назад или сбросить изменения.
