<div align="center">

<img src="docs/banner.png" alt="PolyFill: server UI that stays on screen with shaders on" width="100%">

<br><br>

![Minecraft](https://img.shields.io/badge/Minecraft-1.21_–_26.1-F26A00?style=for-the-badge&labelColor=1C1613)
![Loader](https://img.shields.io/badge/Loader-Fabric-F26A00?style=for-the-badge&labelColor=1C1613)
![Side](https://img.shields.io/badge/Side-Client-F26A00?style=for-the-badge&labelColor=1C1613)
[![License](https://img.shields.io/badge/License-GPL--3.0-F26A00?style=for-the-badge&labelColor=1C1613)](LICENSE)
[![Built with Claude Code](https://img.shields.io/badge/Built_with-Claude_Code-F26A00?style=for-the-badge&labelColor=1C1613&logo=claude&logoColor=white)](#how-its-made)

**English** · [Русский](README.ru.md)

[Install](#install) · [FAQ](#faq)

</div>

---

[AtlantWorld](https://atlantworld.com) has its own HUD, menus and minimap. Turn on a shader pack
and all of it disappears from your screen.

**PolyFill brings the interface back**, so you can play on AtlantWorld with the shaders you like.

## What you get

| | Iris + shader pack | Iris + shader pack + PolyFill |
|---|:---:|:---:|
| HUD | ✗ | ✓ |
| Menus and the items in them | ✗ | ✓ |
| Menu cursor | ✗ | ✓ |
| Minimap | ✗ | ✓ |
| Player body in the UI | ✗ | ✓ |
| First-person guns and hands | ✗ | ✓ |
| Driver and passenger bodies, fading car parts | ✗ | ✓ |
| Tank tracks, bullet tracers, prompts next to cars | ✗ | ✓ |
| Vehicle headlights, neon and beacons | ✗ | ✓ [*](#vehicle-lights) |
| Server menus with a cursor, no black screen | ✗ | ✓ |
| Car decals | ✗ | ✗ |

- **Any Iris shader pack.** Including those that render the world at a reduced resolution. Packs made for Canvas
  (such as Forget-Me-Not) do not work with Iris, with or without PolyFill.
- **The same picture.** The shader pack's fog, bloom and tone mapping never touch the interface.
- **No lag behind the server.** New menus appear without a mod update.
- **Out of the way.** With shaders off the game looks exactly as it does without the mod. Flashback replays are the
  exception.
- **No emote freezes.** The game no longer stops for half a second when someone nearby starts an Emotecraft emote.

## Install

1. Install [Fabric Loader](https://fabricmc.net/use/installer/) 0.16 or newer.
2. Put the jar for your game version into the `mods` folder, next to [Iris](https://modrinth.com/mod/iris).

| Minecraft | File |
|---|---|
| 1.21, 1.21.1 | `polyfill-…+1.21.1.jar` |
| 1.21.2, 1.21.3 | `polyfill-…+1.21.3.jar` |
| 1.21.4 | `polyfill-…+1.21.4.jar` |
| 1.21.5 | `polyfill-…+1.21.5.jar` |
| 1.21.6, 1.21.7, 1.21.8 | `polyfill-…+1.21.8.jar` |
| 1.21.9, 1.21.10 | `polyfill-…+1.21.10.jar` |
| 1.21.11 | `polyfill-…+1.21.11.jar` |
| 26.1, 26.1.1, 26.1.2 | `polyfill-…+26.1.2.jar` |

PolyFill itself does not need Fabric API.

<a id="vehicle-lights"></a>

> **Vehicle lights** work on 1.21, 1.21.1, 1.21.4, 1.21.11 and 26.1. On the other versions the mod only
> brings back the UI.

## FAQ

<details>
<summary><b>Do I need it if I play without shaders?</b></summary>

Not for the interface: without a shader pack it already works. The mod still removes the freezes next to players
who use Emotecraft emotes, and it helps if you film Flashback replays.
</details>

<details>
<summary><b>Does it show anything the server did not send?</b></summary>

No. It only brings back what you already see without shaders: the server interface and vehicle lights.
</details>

<details>
<summary><b>The UI is still missing. What should I check?</b></summary>

Make sure the mod is turned on in its settings and the server resource pack is accepted and loaded. If the UI works
with shaders off and not with shaders on, open an [issue](https://github.com/AtlantReborn/PolyFill/issues) with the
shader pack name and `latest.log`.
</details>

<details>
<summary><b>Can I turn it off without removing it?</b></summary>

Yes. With [Mod Menu](https://modrinth.com/mod/modmenu) installed, open the mod list, pick PolyFill and press the
settings button. It takes effect at once. [Cloth Config](https://modrinth.com/mod/cloth-config) adds the replay
settings to the same screen. Without Mod Menu, close the game and set `"enabled": false` in `config/polyfill.json`.
</details>

<details>
<summary><b>Is the interface visible in Flashback replays?</b></summary>

Yes, when you view from the player who made the recording. In the free camera and from other players it is hidden so
it does not get in the way of filming. To see the recorder's HUD in any camera, turn on "HUD in any camera" in
Flashback's visuals panel, the same option in the PolyFill settings or set `"flashbackHudAnyCamera": true` in
`config/polyfill.json`. To hide it in first person too, turn off "HUD in Flashback replays" in the PolyFill settings
or set `"flashbackHud": false` in `config/polyfill.json`. Works without shaders as well.
</details>

<details>
<summary><b>Does it work with OptiFine?</b></summary>

No, only with Iris.
</details>

## How it's made

PolyFill is made by the AtlantWorld team together with the AI assistant
[Claude Code](https://claude.com/claude-code). It wrote a substantial part of the code and the texts, and drew the
logo and the banner. Commits it took part in list Claude as a co-author.

## License

Copyright © 2026 AtlantWorld and PolyFill contributors. Original project:
[github.com/AtlantReborn/PolyFill](https://github.com/AtlantReborn/PolyFill)

[GPL-3.0](LICENSE) with additional terms in [NOTICE](NOTICE). You may share and modify the mod, but you must credit
AtlantWorld and link to the original project. Modified versions must be marked as modified.

The AtlantWorld name and logo belong to AtlantWorld.

<sub>Not an official Minecraft product. Not affiliated with Mojang, Microsoft or the Iris project.</sub>
