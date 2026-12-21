# Zian Mobs 0.4.1 — 2026-12-21

`/zianstorage` is now unified across Zian mods: each mod checks its own permission (`zianmobs.admin.storage`) and a player without permission no longer sees the command. LuckPerms wildcards (`*`) do not grant the admin permissions; without LuckPerms, OP level 3 is required. Updating all Zian mods at once is recommended (with mixed versions, an admin who only has the LuckPerms node may not get in). The companions screen text no longer covers the buttons with a large GUI scale or in English. New `/zianstorage mobs status|retention` for the SQLite storage.

## Español

`/zianstorage` queda unificado entre los mods Zian: cada mod comprueba su propio permiso (`zianmobs.admin.storage`) y un jugador sin permiso ya no ve el comando. Los comodines de LuckPerms (`*`) no conceden los permisos de administración; sin LuckPerms hace falta OP 3. Se recomienda actualizar todos los mods Zian a la vez (con versiones mezcladas, un admin con solo el nodo de LuckPerms puede no entrar). El texto de la pantalla de compañeros ya no tapa los botones con GUI grande o en inglés. Nuevo `/zianstorage mobs status|retention` para el almacenamiento SQLite.

## Installation / Instalación

Minecraft 1.21.1 · NeoForge 21.1.268 · Java 21. Install the same mod version on client and server, together with Zian Core (required on both sides). Back up your world before upgrading; replace the old JAR instead of keeping both copies.

Instala la misma versión en cliente y servidor, junto con Zian Core (obligatorio en ambos). Haz copia del mundo antes de actualizar; sustituye el JAR antiguo en vez de conservar ambos.
