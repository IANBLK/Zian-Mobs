# Zian Mobs

**Requires Zian Core** (`ziancore`) on client and server. / **Requiere Zian Core** en cliente y servidor.

**Language notice:** The current in-game interface, preset dialogues and administrator messages are primarily Spanish. English localization is incomplete. The English guide explains the controls and includes their Spanish button names. Changing Minecraft to English does not translate administrator-written NPC names, dialogues or configuration text.

[English user and administrator guide](https://github.com/IANBLK/Zian-Mobs/blob/main/docs/GUIDE.md) · [Guía en español](https://github.com/IANBLK/Zian-Mobs/blob/main/docs/GUIA_ES.md)

## Dungeon configuration moved to Zian Mobs / Configuración de dungeons trasladada

Dungeon zones, mobs, bosses, waves, encounters and mob/boss loot tables have moved from **Zian Manager to Zian Mobs**. Configure combat in Zian Mobs. Manager retains chest loot, vaults, NPCs/trades, entrances and world time limits. For existing Manager definitions, use the guarded import preview in Mobs after backing up the world; pending delivery receipts are not moved.

La configuración de zonas de dungeon, mobs, jefes, oleadas, encuentros y tablas de loot de mobs/jefes pasó de **Zian Manager a Zian Mobs**. Las definiciones antiguas se conservan para importarlas con la vista previa protegida de Mobs; respalda el mundo antes y no elimines los datos antiguos. Los recibos de entregas pendientes no se trasladan.

Create animated creatures, bosses and dungeon encounters through native in-game menus. Includes fantasy equipment and a personal collection of 29 companions. No encounters or natural spawning are enabled automatically.

## Custom enemies and combat rewards
Configure hostile creatures and combat NPCs, attributes, equipment, abilities, boss bars and personal mob/boss reward tables. Entity selectors focus on dungeon-suitable mobs and included custom models. Rewards use persistent delivery records, a personal pending-rewards view and administrative review of uncertain operations.

## Simple zones, optional bosses
Choose a center floor block, set the region and select the mob group once. Repeat it for 1–16 waves, with automatic group scaling: 1–3 mobs initially, two more per additional player and a maximum of eight. Configure time between waves and zone reuse separately. Add a final boss when desired. The advanced encounter editor can order, insert and remove wave/boss stages, including boss-first encounters.

Use safe area spawning or saved points inside the chosen region. The center marker and wireframe reflect that region. Safe slabs and one-block suspended platforms work without a deep floor. Zone setup does not build a dungeon or generate a world for you.

## Companions and equipment
Unlock, summon, recall, heal and upgrade companions from the collection/refuge menu. One active companion per owner, persistent health and revival timers. Owners can set a free personal name of up to 32 Unicode characters and reset it later; names survive reconnects and restarts without resetting stats or health. Equipment includes animated fantasy weapons, defensive tools and cooldown-based abilities.

## Installation and commands
Minecraft 1.21.1, Java 21, NeoForge 21.1.259+ for Minecraft 1.21.1, and GeckoLib 4.9.3–4.x on client and server. Zian Manager, Cobblemon, MythicMobs and ModelEngine are not required. Administrators open /zianmobs; players can consult /zianmobs pending and use their companion menu. Back up the world before updates or guarded Manager imports. Import previews avoid overwriting IDs and do not move pending delivery receipts.

## License and artwork
Original code uses MIT; third-party art remains under its separate notices and permissions. The maintainer identifies https://es.namemc.com/ as the source of the 27 additional NPC skins and states they are publicly distributed. This does not attribute authorship to NameMC or Zian and does not relicense those skins as MIT. GeckoLib is a separate required dependency; SQLite comes from Zian Core.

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



[Spanish guide](https://github.com/IANBLK/Zian-Mobs/blob/main/docs/GUIA_ES.md) · [Issues](https://github.com/IANBLK/Zian-Mobs/issues)

![Flying companion](https://raw.githubusercontent.com/IANBLK/Zian-Mobs/v0.2.0/docs/images/vuelo-ascua.png)
