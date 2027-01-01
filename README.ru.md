<div align="center">

<img src="docs/banner.png" alt="PolyFill: серверный интерфейс остаётся на экране с включёнными шейдерами" width="100%">

<br><br>

![Minecraft](https://img.shields.io/badge/Minecraft-1.21_–_26.1-F26A00?style=for-the-badge&labelColor=1C1613)
![Загрузчик](https://img.shields.io/badge/Загрузчик-Fabric-F26A00?style=for-the-badge&labelColor=1C1613)
![Сторона](https://img.shields.io/badge/Сторона-клиент-F26A00?style=for-the-badge&labelColor=1C1613)
[![Лицензия](https://img.shields.io/badge/Лицензия-GPL--3.0-F26A00?style=for-the-badge&labelColor=1C1613)](LICENSE)
[![Сделано с Claude Code](https://img.shields.io/badge/Сделано_с-Claude_Code-F26A00?style=for-the-badge&labelColor=1C1613&logo=claude&logoColor=white)](#как-сделан)

[English](README.md) · **Русский**

[Установка](#установка) · [Вопросы](#вопросы)

</div>

---

У [AtlantWorld](https://atlantworld.com) свой HUD, меню и мини-карта. Стоит включить шейдерпак,
и всё это пропадает с экрана.

**PolyFill возвращает интерфейс**: играй на AtlantWorld с любимыми шейдерами.

## Что это даёт

| | Iris + шейдерпак | Iris + шейдерпак + PolyFill |
|---|:---:|:---:|
| HUD | ✗ | ✓ |
| Меню и предметы в них | ✗ | ✓ |
| Курсор в меню | ✗ | ✓ |
| Мини-карта | ✗ | ✓ |
| Тело игрока в интерфейсе | ✗ | ✓ |
| Оружие и руки от первого лица | ✗ | ✓ |
| Тела водителя и пассажиров, полупрозрачные детали машин | ✗ | ✓ |
| Гусеницы танка, трассеры пуль, подсказки у машин | ✗ | ✓ |
| Фары, неон и мигалки машин | ✗ | ✓ [*](#свет-машин) |
| Меню сервера с курсором без чёрного экрана | ✗ | ✓ |
| Наклейки на машинах | ✗ | ✗ |

- **Любой шейдерпак для Iris.** В том числе те, что рисуют мир в уменьшенном разрешении. Паки для Canvas
  (например, Forget-Me-Not) с Iris не работают и без PolyFill.
- **Та же картинка.** Туман, свечение и тонирование шейдерпака на интерфейс не попадают.
- **Не отстаёт от сервера.** Новые меню появляются без обновления мода.
- **Не мешает.** Без шейдеров игра выглядит так же, как без мода. Исключение — реплеи Flashback.
- **Без рывков от эмоций.** Игра не замирает на полсекунды, когда рядом включают эмоцию Emotecraft.

## Установка

1. Поставь [Fabric Loader](https://fabricmc.net/use/installer/) 0.16 или новее.
2. Положи jar под свою версию игры в папку `mods`, рядом с [Iris](https://modrinth.com/mod/iris).

| Minecraft | Файл |
|---|---|
| 1.21, 1.21.1 | `polyfill-…+1.21.1.jar` |
| 1.21.2, 1.21.3 | `polyfill-…+1.21.3.jar` |
| 1.21.4 | `polyfill-…+1.21.4.jar` |
| 1.21.5 | `polyfill-…+1.21.5.jar` |
| 1.21.6, 1.21.7, 1.21.8 | `polyfill-…+1.21.8.jar` |
| 1.21.9, 1.21.10 | `polyfill-…+1.21.10.jar` |
| 1.21.11 | `polyfill-…+1.21.11.jar` |
| 26.1, 26.1.1, 26.1.2 | `polyfill-…+26.1.2.jar` |

Самому PolyFill Fabric API не нужен.

<a id="свет-машин"></a>

> **Свет машин** работает на 1.21, 1.21.1, 1.21.4, 1.21.11 и 26.1. На остальных версиях мод возвращает
> только интерфейс.

## Вопросы

<details>
<summary><b>Нужен ли мод, если я играю без шейдеров?</b></summary>

Для интерфейса нет: без шейдерпака он и так работает. Но рывки рядом с игроками, которые включают эмоции
Emotecraft, мод убирает и без шейдеров. Ещё он пригодится, если снимаешь реплеи во Flashback.
</details>

<details>
<summary><b>Показывает ли он то, чего сервер не присылал?</b></summary>

Нет. Он возвращает только то, что и так видно без шейдеров: интерфейс сервера и свет машин.
</details>

<details>
<summary><b>Интерфейса всё равно нет. Что проверить?</b></summary>

Проверь, что мод включён в настройках, а ресурспак сервера принят и загружен. Если без шейдерпака интерфейс
есть, а с ним нет, заведи [issue](https://github.com/AtlantReborn/PolyFill/issues) с названием шейдерпака и файлом
`latest.log`.
</details>

<details>
<summary><b>Можно ли выключить мод, не удаляя его?</b></summary>

Да. Если стоит [Mod Menu](https://modrinth.com/mod/modmenu), открой список модов, выбери PolyFill и нажми кнопку
настроек. Действует сразу. С [Cloth Config](https://modrinth.com/mod/cloth-config) там же появятся настройки реплеев.
Без Mod Menu закрой игру и поставь `"enabled": false` в файле `config/polyfill.json`.
</details>

<details>
<summary><b>Виден ли интерфейс в реплеях Flashback?</b></summary>

Да, если смотреть от лица игрока, который вёл запись. В свободной камере и от лица других игроков интерфейс скрыт,
чтобы не мешать съёмке. Чтобы HUD записавшего игрока был виден в любой камере, включи «HUD в любой камере» в панели
«Визуальные эффекты» Flashback, такую же галочку в настройках PolyFill или поставь `"flashbackHudAnyCamera": true` в
`config/polyfill.json`. Чтобы убрать его и от первого лица, выключи «HUD в реплеях Flashback» в настройках PolyFill
или поставь `"flashbackHud": false` в `config/polyfill.json`. Работает и без шейдеров.
</details>

<details>
<summary><b>Работает ли с OptiFine?</b></summary>

Нет, только с Iris.
</details>

## Как сделан

PolyFill делает команда AtlantWorld вместе с нейросетью [Claude Code](https://claude.com/claude-code). Она писала
значительную часть кода и тексты, рисовала логотип и баннер. В коммитах с её участием Claude указан соавтором.

## Лицензия

Copyright © 2026 AtlantWorld и участники PolyFill. Оригинальный проект:
[github.com/AtlantReborn/PolyFill](https://github.com/AtlantReborn/PolyFill)

[GPL-3.0](LICENSE) с дополнительными условиями в [NOTICE](NOTICE). Мод можно распространять и менять, но обязательно
указывать AtlantWorld и давать ссылку на оригинальный проект. Изменённые версии нужно помечать как изменённые.

Название и логотип AtlantWorld принадлежат AtlantWorld.

<sub>Не является официальным продуктом Minecraft. Не связан с Mojang, Microsoft и проектом Iris.</sub>
