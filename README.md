# Life Series Mod

**Life Series Mod** adds exciting, configurable PvP & survival power-ups inspired by the Life Series! Players automatically receive a random power-up when joining and a new random power-up every time they die and respawn.

---

## ✨ Features & Power-Ups

| Power-Up | ID | Controls | Description |
|---|---|---|---|
| **Crystal Throw** | `crystal_throw` | `C` toggle, **Right-Click** throw | Summon an End Crystal overhead (arms raised) and throw it like a normal interactive crystal. Punch, shoot arrows, or chain-blast it to detonate. Configurable max entity damage (default **6 hearts**) & terrain damage toggle (**OFF** by default). |
| **Health Vision** | `health_vision` | **Always ON** (passive) | Automatically see other players' **hearts (`❤ HP/Max`)** and **current power-up** floating above their heads. |
| **Sword Throw** | `sword_throw` | `C` | Throws a spinning sword in a **circular boomerang arc** that damages and knocks back enemies before returning to you. Uses your held sword visually (or a diamond sword by default). |
| **Axe Throw** | `axe_throw` | `C` | Same spinning circular boomerang mechanic as Sword Throw, with higher default damage and knockback. |
| **Invisibility** | `invisibility` | `C` | Go **100% invisible** — hiding your player model, **armor**, held items, cape, and nametag — for **5 seconds** (default). Hitting any player or mob ends invisibility immediately, applies **Poison (2s)**, and deals **+1 heart** bonus damage. |

---

## HUD Icon
- Shows your active power-up right **between your Health bar and Hunger bar**.
- **Green border:** Ready (or passive `ON`)
- **Pulsing magenta border:** Holding End Crystal overhead
- **Pulsing cyan border:** Invisibility active (with remaining seconds)
- **Dark sweep + timer:** Cooldown countdown

---

## In-Game Config GUI (`H`)
Press **`H`** in-game to open the tabbed **Life Series Power-Ups Config** screen:
- **Crystal:** Max Entity Damage (`0–40` hearts), Terrain Damage (`ON`/`OFF`), Cooldown (`1–60s`)
- **Weapons:** Sword Damage/Cooldown, Axe Damage/Cooldown
- **Invisibility:** Duration (`1–30s`), Cooldown (`1–60s`), Ambush Bonus Damage (`0–10` hearts), Poison Duration (`0–15s`)

Settings are saved to `config/life-series-mod-powerups.json` on the server and synced automatically to all connected players. *(Singleplayer host can always save; multiplayer requires OP level 2.)*

---

## Commands
- `/powerup list` — List all available power-ups
- `/powerup info [player]` — Check current power-up and cooldown status
- `/powerup set <powerup> [players]` — Assign a specific power-up (alias: `/powerup give`)
- `/powerup random [players]` — Assign a random power-up
- `/powerup clear [players]` — Clear current power-up
- `/powerup reset [players]` — Reset cooldown to ready immediately (aliases: `/powerup ready`, `/powerup cooldown reset`)

---

## Installation
### Forge (`1.20.1`)
1. Install **Minecraft Forge** for `1.20.1` (`47.x+`).
2. Drop `life-series-mod-1.0.0.jar` into your `mods/` folder.
3. Launch the game!

### Fabric (`1.20.1`)
1. Install **Fabric Loader** for `1.20.1` and **Fabric API**.
2. Drop `life-series-mod-fabric-1.20.1-1.0.0.jar` into your `mods/` folder.
3. Launch the game!

---

## Controls
- **`C`** — Use / Summon / Toggle Power-Up
- **Right-Click** — Throw held End Crystal
- **`H`** — Open Power-Ups Config GUI

*(All keybinds can be changed in **Options → Controls → Key Binds → Life Series Power-Ups**.)*

---

## Building From Source
- **Forge JAR:** `./gradlew build` → `build/libs/life-series-mod-1.0.0.jar`
- **Fabric JAR:** `cd fabric && ../gradlew build` (or `./gradlew build` inside `fabric/`) → `fabric/build/libs/life-series-mod-fabric-1.20.1-1.0.0.jar`
