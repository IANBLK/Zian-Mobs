# Zian Mobs

Animated creatures, bosses, wave zones, durable rewards and companions, all configured in game. / Criaturas animadas, jefes, zonas con oleadas, recompensas que no se pierden y compañeros, todo configurado en el juego.

## 📖 Guide / Guía

**Full guide with installation, commands, permissions and configuration:** [English](https://ianblk.github.io/Zian-Docs/en/mobs/) · [Español](https://ianblk.github.io/Zian-Docs/mobs/)

All Zian mods: [ianblk.github.io/Zian-Docs/en](https://ianblk.github.io/Zian-Docs/en/) · [ianblk.github.io/Zian-Docs](https://ianblk.github.io/Zian-Docs/)

## What it does

- **Mobs, bosses and combat NPCs:** templates with health, damage, armor, size, effects, equipment, abilities and boss bars.
- **Zones and encounters:** pick a region and a mob group, set 1–16 waves (groups scale with the number of players) and an optional final boss. The advanced editor orders, inserts and removes stages.
- **Personal rewards:** weighted loot tables delivered to each player, with persistent delivery records, a pending-rewards view (`/zianmobs pending`) and admin review of uncertain deliveries.
- **Companions:** a collection of 29 companions that an administrator unlocks and players summon, heal, upgrade and rename.
- **Ranking (Top)** with holograms, seasons and per-player statistics, plus animated fantasy equipment.
- **Nothing starts by itself:** no encounters or natural spawns until you create and enable a zone.
- Combat definitions from old Zian Manager versions can be imported with a guarded preview. Optional SQLite storage through Zian Core.

## Requirements

Install on **client and server**:

| | Version |
|---|---|
| Minecraft | 1.21.1 |
| NeoForge | 21.1.268 (21.1.259 or newer) |
| Java | 21 |
| GeckoLib | 4.9.6 (4.9.3 or newer 4.x) |
| **Zian Core** | 1.0.0 or newer (required) |

Zian Manager, Cobblemon, MythicMobs and ModelEngine are **not** required.

**Language notice:** most in-game texts are written in Spanish first; English translations exist, but names and texts written by the administrator are never translated.

## Español

- **Mobs, jefes y NPC de combate** con plantillas; **zonas con 1 a 16 oleadas** y jefe final opcional; **recompensas personales** con registro de entregas pendientes.
- **29 compañeros** que el jugador invoca, cura, mejora y renombra; **ranking (Top)** con hologramas y temporadas; equipamiento de fantasía animado.
- Nada aparece solo: hasta que creas y activas una zona, no pasa nada.
- Requisitos: Minecraft 1.21.1, NeoForge 21.1.268, Java 21, GeckoLib 4.9.6 y **Zian Core**, en cliente y servidor.
- **Guía completa:** [ianblk.github.io/Zian-Docs/mobs](https://ianblk.github.io/Zian-Docs/mobs/)

## Latest update — 0.4.1

`/zianstorage` is now unified across Zian mods: each mod checks its own permission (`zianmobs.admin.storage`) and a player without permission no longer sees the command. LuckPerms wildcards (`*`) do not grant the admin permissions; without LuckPerms, OP level 3 is required. Updating all Zian mods at once is recommended (with mixed versions, an admin who only has the LuckPerms node may not get in). The companions screen text no longer covers the buttons with a large GUI scale or in English. New `/zianstorage mobs status|retention` for the SQLite storage.

## Novedades — Español

`/zianstorage` queda unificado entre los mods Zian: cada mod comprueba su propio permiso (`zianmobs.admin.storage`) y un jugador sin permiso ya no ve el comando. Los comodines de LuckPerms (`*`) no conceden los permisos de administración; sin LuckPerms hace falta OP 3. Se recomienda actualizar todos los mods Zian a la vez (con versiones mezcladas, un admin con solo el nodo de LuckPerms puede no entrar). El texto de la pantalla de compañeros ya no tapa los botones con GUI grande o en inglés. Nuevo `/zianstorage mobs status|retention` para el almacenamiento SQLite.

Minecraft 1.21.1 · NeoForge · Java 21. Install the same mod version on client and server. Back up your world before upgrading; replace the old JAR instead of keeping both copies.


## Fantasy equipment

The original **46 fantasy equipment and decorative items** remain available, alongside four Titan armor pieces, the Titan Double Sword and Titan Gauntlet. Fantasy names and short decorated lore preserve existing anvil names and enchantments.

![Equipment catalogue](https://raw.githubusercontent.com/IANBLK/Zian-Mobs/v0.2.0/docs/images/equipment-catalog.png)

*   Carnivoret: poison for 2 seconds, except scythes. Scythes deal **14 total damage**; critical hits heal **10% maximum health** and grant regeneration I for **5 seconds**, with a **30-second cooldown**.
*   Crimson Ruby: bleeding for 2 seconds. Dark Queen: Wither for 2 seconds. Purple World: weakness for 2 seconds.
*   Valentines: critical hits heal 10% maximum health and grant regeneration I for 5 seconds. Master Sword: heal 20% and regeneration I for 10 seconds. Both use a 30-second cooldown; weapon healing shares a persistent cooldown.
*   Hylian Shield: a valid block grants resistance I and regeneration I for 10 seconds; cooldown 30 seconds.
*   Right-click staffs cast sonic, Wither-skull or dragon attacks; cooldown 30 seconds, without terrain destruction. Enhanced bows have stronger shots and shorter draw time.
*   Revival wings and the edible blessed Toffy Rupee retain their special abilities.

### Titan equipment

The armor uses native netherite-based properties and supports enchantments. The chestpiece adjusts to **wide and slim skins**. The double sword deals **10 total damage** at **1.6 attack speed**.

Use the sword in the main hand and gauntlet in the offhand. A valid melee critical hit against a mob or a melee mob kill grants **regeneration II, absorption IV, resistance I, fire resistance I and night vision I** for **30 seconds**, with a **60-second cooldown**. All four Titan armor pieces change duration and cooldown to **45 seconds each**.

Gems illuminate while the blessing is active; bloom depends on the shader. The offhand gauntlet can also save its wearer through native totem behavior: **one gauntlet is consumed**, subject to native damage bypasses and cancellation rules.

![Titan armor on wide and slim skins](https://raw.githubusercontent.com/IANBLK/Zian-Mobs/v0.2.0/docs/images/thanos-anchos-y-delgados.png)

## Commands and permissions

*   `/companions`, `/ziancompanions`, `/zianmobs companions`: public collection menu.
*   `/zianmobs`: operator interface, administration requires **permission level 2**.
*   `/zianmobs pending`: pending personal rewards.
*   `/zianmobs companion grant <player|UUID> <companion> [seconds]`: unlock. Omit duration or use `0` for permanent access; timed grants require at least 10 seconds.
*   `/zianmobs companion revoke <player|UUID> <companion>`: remove access and withdraw an active companion.
*   `/zianmobs companion status <player|UUID> <companion>`: access, levels and revival wait.

Example: `/zianmobs companion grant Steve cubee_fire 3600` unlocks Ascua for one hour. Player names require an online player; use a UUID for offline management. Unlocks are managed by Zian Mobs; ranks are not automatically synchronized. A command-whitelist plugin may separately require allowing the public menu commands. Keep administrative commands restricted.



[Guide (English)](https://ianblk.github.io/Zian-Docs/en/mobs/) · [Guía (español)](https://ianblk.github.io/Zian-Docs/mobs/) · [Issues](https://github.com/IANBLK/Zian-Mobs/issues)

![Flying companion](https://raw.githubusercontent.com/IANBLK/Zian-Mobs/v0.2.0/docs/images/vuelo-ascua.png)
