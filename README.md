# Elytra Assistant

[![Modrinth Downloads](https://img.shields.io/modrinth/dt/elytra-assistant?style=flat-square&logo=modrinth&label=Modrinth)](https://modrinth.com/mod/elytra-assistant)
[![CurseForge Downloads](https://img.shields.io/curseforge/dt/1181141?style=flat-square&logo=curseforge&label=CurseForge)](https://www.curseforge.com/minecraft/mc-mods/elytra-assistant)
[![GitHub Release](https://img.shields.io/github/v/release/Xurify/ElytraAssistant?style=flat-square&logo=github)](https://github.com/Xurify/ElytraAssistant/releases)
![Environment: Client](https://img.shields.io/badge/Environment-Client-1976d2?style=flat-square)
[![Mod Loader: Fabric](https://img.shields.io/badge/Loader-Fabric%20%7C%20Quilt-dbd0b4?style=flat-square)](https://fabricmc.net/)

Elytra Assistant is a client-side Minecraft mod that automates Elytra and chestplate swapping, shows flight telemetry and remaining flight time, warns before your Elytra breaks, auto-swaps to a spare Elytra mid-flight, and blocks accidental firework launches. It runs completely on your client, so no server install is required.

> **Multiplayer note:** Some competitive or PvP servers disallow automatic armor swapping. Always check your server's client mod rules before leaving Auto Elytra enabled. You can toggle auto-swap off in the config and still use the flight HUD, tooltip, durability warning, and firework guard.

## Features

- **Auto-equip Elytra & chestplate restore:** Equips your healthiest usable Elytra when you double-jump, jump mid-air, or jump during a fall, and restores your original chestplate when you land on ground or in water. Works with vanilla and modded chestplates.
- **Pre-impact safe landing swap:** Swaps your chestplate back right before a hard ground impact or steep dive so your armor absorbs fall and kinetic damage.
- **Manual swap keybind:** Press `` ` `` / `~` (configurable in Controls) to swap between your Elytra and chestplate at any time.
- **Low-durability warning:** Plays an alert sound and shows an action-bar warning when your Elytra drops below a configurable durability percentage (default: 10%).
- **Auto-swap to spare Elytra:** Automatically swaps to a healthier Elytra from your inventory mid-flight before your equipped one breaks (default: at 5 durability left).
- **Minimal flight HUD:** Optional compact overlay shown only while gliding with speed (b/s), altitude (Y), pitch angle (highlighted at optimal glide angle), and remaining flight time.
- **Remaining flight time tooltip:** Displays estimated flight time on Elytra tooltips based on durability and Unbreaking level.
- **Firework rocket waste prevention:** Configurable restriction modes (`Off`, `Elytra equipped`, `Flight only`) that block wasted rockets on air, blocks, and entities when you are not gliding.

## Installation

1. Install [Fabric Loader](https://fabricmc.net/) (or Quilt) and [Fabric API](https://modrinth.com/mod/fabric-api).
2. Download Elytra Assistant from [Modrinth](https://modrinth.com/mod/elytra-assistant) or [CurseForge](https://www.curseforge.com/minecraft/mc-mods/elytra-assistant).
3. Place the JAR in your `mods` folder.
4. *(Optional)* Install [Mod Menu](https://modrinth.com/mod/modmenu) and [Cloth Config API](https://modrinth.com/mod/cloth-config) for the in-game configuration screen. Cloth Config is optional; without it, settings load directly from `config/elytraassistant.json`.

## Keybinds

| Action | Default key | Category |
| --- | --- | --- |
| Toggle Elytra / Chestplate | `` ` `` / `~` (Grave) | Elytra Assistant |

## Configuration

Open **Mods -> Elytra Assistant -> Configure** via Mod Menu (with Cloth Config installed), or edit `config/elytraassistant.json`.

| Setting | Default | Description |
| --- | --- | --- |
| **Auto Elytra Enabled** | `true` | Automatically swaps between chestplate and Elytra on takeoff and landing. |
| **Restore Chestplate in Water** | `true` | Restores your chestplate when landing in water. |
| **Safe Landing Swap** | `true` | Swaps back to your chestplate right before a hard landing or steep dive impact. |
| **Safe Landing Distance** | `2.5` | Lookahead distance (blocks) below the player for pre-impact chestplate restore. |
| **Low Durability Warning** | `true` | Alerts you when equipped Elytra durability drops below the warning percentage. |
| **Warning Threshold (%)** | `10` | Durability percentage that triggers the low-durability warning (`1` to `50`). |
| **Warning Sound** | `true` | Plays an alert sound with the low-durability warning. |
| **Auto-Swap Spare Elytra** | `true` | Automatically equips a spare Elytra from your inventory mid-flight before yours breaks. |
| **Spare Swap Threshold** | `5` | Remaining durability floor that triggers the spare Elytra swap (`2` to `50`). |
| **Rocket Restriction** | `Off` | Controls when fireworks are blocked (`Off`, `Elytra equipped`, `Flight only`). |
| **Show Estimated Flight Time** | `true` | Displays remaining flight time on Elytra tooltips. |
| **Show Flight HUD** | `false` | Optional compact flight bar shown while gliding (off by default). |
| **Flight HUD Position** | `Top Left` | Placement for the flight HUD (`Top Left`, `Top Right`, `Bottom Left`, `Bottom Right`, `Above Hotbar`). |
| **Flight HUD Scale (%)** | `75` | Size of the compact flight HUD (`50` to `150`). |
| **Flight HUD Offset X / Y** | `0` / `0` | Horizontal and vertical pixel nudge (`-300` to `300`) to avoid overlapping minimaps or other HUD mods. |
| **Vertical Velocity Threshold** | `100` | Vertical velocity sensitivity for mid-air activation (`0` to `1000`, divided by `1000`). |
| **Air Ticks Threshold** | `5` | Minimum ticks in air before landing restore and fall checks apply. |
| **Minimum Fall Distance** | `3000` | Fall distance before pressing Jump activates Elytra (`0` to `10000`, divided by `1000` blocks). |
| **Mid-air Activation Threshold** | `10` | Minimum air ticks before mid-air jump activates Elytra. |
| **Enable Debug Logs** | `false` | Writes detailed swap diagnostics to the Minecraft log file. |

## Translations

Supported languages: English (`en_us`), Chinese Simplified (`zh_cn`), Spanish (`es_es`), Portuguese Brazil (`pt_br`), German (`de_de`), French (`fr_fr`), Russian (`ru_ru`), Japanese (`ja_jp`), Korean (`ko_kr`), and Slovak (`sk_sk`). Translation pull requests are welcome!

## Modpacks & compatibility

- Client-side only; works on vanilla, Paper, Spigot, Fabric, and NeoForge servers (subject to server rules).
- Free to include in any Modrinth, CurseForge, or private modpack.

## Development

- **Java:** Java 25 is required for Minecraft 26.x.
- **Build & test:** `./gradlew check build` (or `gradlew.bat check build` on Windows).
- **Formatting:** Uses [Spotless](https://github.com/diffplug/spotless) (`./gradlew spotlessApply`).
- **Automated publishing:** Configure `MODRINTH_TOKEN`, `CURSEFORGE_TOKEN`, and/or `GITHUB_TOKEN` and run `./gradlew publishMods`.

## Community & Links

- [Questions & Ideas (GitHub Discussions)](https://github.com/Xurify/ElytraAssistant/discussions)
- [Report a Bug (GitHub Issues)](https://github.com/Xurify/ElytraAssistant/issues)
- [Modrinth](https://modrinth.com/mod/elytra-assistant)
- [CurseForge](https://www.curseforge.com/minecraft/mc-mods/elytra-assistant)

## License

This project is licensed under the MIT License. See [LICENSE](LICENSE) for details.
