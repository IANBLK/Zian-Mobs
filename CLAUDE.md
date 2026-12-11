# Zian-Mobs

Jefes, zonas, recompensas y compañeros (`companions`). No depende de Cobblemon. Contiene `YouerUxSmoke`.

## Reglas fijas (detalle en la skill `zian-mods`)

- Responde y escribe commits y PRs en español. Un hallazgo = un commit con su número; un lote = una rama (`fix/lote-x`) = un PR. Nunca se toca `main`.
- No reformatear líneas que no cambias. No subir jars. No subir dependencias fuera de ramas `chore/*`.
- No cambiar formatos de datos guardados sin migración. Los ids de registro son intocables.
- Todo subcomando admin lleva `.requires` explícito (en Youer olvidarlo lo abre a todos). Lo nuevo no depende de plugins: debe funcionar en NeoForge puro.
- Texto nuevo en `es_es`, `en_us` y `es_mx` con las mismas claves; el `es_es` existente no cambia salvo que Ian lo pida (el hook solo avisa).
- Toda función nueva trae su configuración editable dentro del juego (por ahora solo OP).
- No des nada por terminado sin compilar y probar; si no puedes, dilo.
- Pruebas completas con el banco (`D:\Claude\zian\banco`, skill `zian-banco`) antes de pedir prueba o fusión.

## Compilar y probar (Windows)

- `.\gradlew.bat build`. Para gastar menos tokens usa el resumen de la skill `zian-mods` (sección "Cómo gastar pocos tokens").

## Este repo

- `CompanionPublicAccess.ROOTS`: no añadir raíces nuevas (duplicaría el comando). Raíces con puente: `companions`, `ziancompanions`, `companeros` (y `zianmobs` en `BRIDGE_ROOTS`).
- `YouerUxSmoke`: no se borra; si se mueve a pruebas debe seguir ejecutándose (`-Dzian.ux.smoke=true`, mundo `mobs-smoke-ux`) y pasar tras cada lote.
- Assets con marca (D3): son packs públicos usados con créditos; **no se retiran ni se reemplazan**.
- Tamaño de mobs y NPC de combate: 0,5 a 8 (`MobScale`, atributo SCALE); un mob que no cabe en su zona avisa a los OP (`ZoneFit`).
- Estadísticas (`MobsStats`, `stats/`, `stats.json` con `formatVersion`; si es futura queda solo lectura): total y temporada. `/zianmobs top [categoría] [temporada|total]` (nodo `zianmobs.top`, pestaña Top) y `/zianmobs stats` (`zianmobs.admin.stats`: ver, reset-temporada con confirmar, holograma poner/mover/ajustar/quitar/ir/lista, categoría). Hologramas del ranking en `StatsHolograms`, panel «Hologramas del ranking»; el editor de criaturas y zonas muestra nombre e id, cabe/no cabe y estado.
