# Changelog

## 1.2.0 (Minecraft 26.3)

### New features
- **Minecraft 26.3 support** (Fabric and Quilt compatible).
- **Pre-impact Safe Landing swap:** Automatically swaps your chestplate back right before a hard ground impact or steep dive so your armor absorbs fall/kinetic damage.
- **Low-durability warning:** Sound and action-bar warning when your Elytra drops below a configurable durability percentage (default: 10%).
- **Auto-swap to spare Elytra:** Automatically equips a healthier Elytra from your inventory mid-flight before your current Elytra breaks (default: at 5 durability left).
- **Minimal Flight HUD:** Optional compact gliding overlay showing speed (b/s), altitude (Y), pitch angle (highlighted at optimal glide angle), and remaining flight time.
- **Water landing restore:** Restores your chestplate when landing in water.
- **9 new translations:** `zh_cn`, `es_es`, `pt_br`, `de_de`, `fr_fr`, `ru_ru`, `ja_jp`, `ko_kr`, and `sk_sk`.

### Improvements & fixes
- **Modded chestplate support:** Replaced the hardcoded 6-item vanilla chestplate list with `Equippable` chest-slot detection, supporting modded armor and newer vanilla chestplates.
- **Smart Elytra selection:** Skips broken Elytras (1 durability left) and prefers the healthiest / highest-Unbreaking Elytra when equipping.
- **Cloth Config is now optional:** Settings load from `config/elytraassistant.json` with zero external config-library dependency; Cloth Config is still used automatically for the in-game Mod Menu GUI when installed.
- **Metadata fixes:** Set `environment` to `client`, fixed `fabric.mod.json` license to `MIT`, added Mod Menu links, fixed duplicate firework tooltip text, and updated `README.md`.
