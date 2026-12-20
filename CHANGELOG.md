# Zian Mobs 0.4.0 — 2026-12-19

New bosses **Frostmaw** (Alpha Yeti) and **Zelvadia** (dragon with sleep, flight, knockdown and vulnerability), seeded into existing worlds without overwriting admin ids; boss attacks are editable in game. New dungeon mobs Succubus and Dead Traveler Skeleton, and the Nightfall weapon set. Ranking holograms with names, move/adjust commands and a confirmation before removing the nearest one. Clearer creature and zone editor, and OP warnings when a creature does not fit its zone. Boss hits never exceed 80% of the target's max health; area attacks need line of sight. A damaged seeding marker no longer disables zones. GeckoLib 4.9.6. Mob size and ranking stats are configurable, tooltips follow the shared design, and every text is available in English. Review fixes included.

Requires **Zian Core** (`ziancore`) on client and server: it provides the SQLite driver, so the jar is much smaller. Built for NeoForge 21.1.268 with updated dependencies.

## Español

Nuevos jefes **Frostmaw** (Yeti Alfa) y **Zelvadia** (dragón con sueño, vuelo, derribo y vulnerabilidad), sembrados en mundos existentes sin pisar ids del admin; los ataques de los jefes se editan en el juego. Nuevos mobs de dungeon Súcubo y Esqueleto del Viajero Muerto, y el set de armas Anochecer. Hologramas del ranking con nombre, comandos mover/ajustar y confirmación antes de quitar el más cercano. Editor de criaturas y zonas más claro y avisos a los OP cuando una criatura no cabe en su zona. Ningún golpe de jefe supera el 80% de la vida máxima del objetivo y los ataques de área exigen línea de visión. Un marcador de siembra dañado ya no apaga las zonas. GeckoLib 4.9.6. El tamaño de los mobs y las estadísticas del ranking son configurables, los tooltips siguen el diseño común y todos los textos están en inglés. Incluye las correcciones de la revisión.

Requiere **Zian Core** (`ziancore`) en cliente y servidor: aporta el driver SQLite y el jar pesa mucho menos. Compilado para NeoForge 21.1.268 con dependencias actualizadas.

## Installation / Instalación

Minecraft 1.21.1 · NeoForge 21.1.268 · Java 21. Install the same mod version on client and server, together with Zian Core (required on both sides). Back up your world before upgrading; replace the old JAR instead of keeping both copies.

Instala la misma versión en cliente y servidor, junto con Zian Core (obligatorio en ambos). Haz copia del mundo antes de actualizar; sustituye el JAR antiguo en vez de conservar ambos.

---

# Zian Mobs 0.3.2 — 2026-10-19

## Dungeon configuration moved to Zian Mobs / Configuración de dungeons trasladada

Dungeon zones, mobs, bosses, waves, encounters and mob/boss loot tables have moved from **Zian Manager to Zian Mobs**. Configure combat in Zian Mobs. Manager retains chest loot, vaults, NPCs/trades, entrances and world time limits. For existing Manager definitions, use the guarded import preview in Mobs after backing up the world; pending delivery receipts are not moved.

La configuración de zonas de dungeon, mobs, jefes, oleadas, encuentros y tablas de loot de mobs/jefes pasó de **Zian Manager a Zian Mobs**. Las definiciones antiguas se conservan para importarlas con la vista previa protegida de Mobs; respalda el mundo antes y no elimines los datos antiguos. Los recibos de entregas pendientes no se trasladan.

Unified custom mobs, bosses, dungeon zones, mob/boss reward tables, waves and ordered encounters in Zian Mobs, with guarded preview/import of legacy Manager definitions. Simple zones repeat the selected mob group for 1–16 waves: 1–3 initial mobs, +2 per additional player, maximum 8, with separate wave and zone-reuse delays and an optional final boss. Advanced encounters can interleave waves and bosses. Restored the center-floor marker and matching region preview; saved spawn points support slabs and one-block suspended platforms. NPC skin selectors include named appearances. Companion owners can now set a free personal name of up to 32 Unicode characters, search by nickname and restore the original name. Names persist separately without changing health, stats, cooldowns or collection ownership. Protocol mobs-ux-12: update both sides.

## Español

Mobs, jefes, zonas, oleadas, encuentros y tablas de loot de combate quedan reunidos en Zian Mobs. Configuración simple con un grupo repetido, 1–16 oleadas, 1–3 mobs iniciales, +2 por jugador adicional hasta 8, pausas y reutilización independientes y jefe final opcional. Admite puntos seguros sobre losas y plataformas de un bloque. Compañeros con nombre personal gratuito, persistente y restablecimiento del nombre original, sin alterar vida ni mejoras.

## Installation / Instalación

Minecraft 1.21.1 · NeoForge · Java 21. Install the same mod version on client and server. Back up your world before upgrading; replace the old JAR instead of keeping both copies.
