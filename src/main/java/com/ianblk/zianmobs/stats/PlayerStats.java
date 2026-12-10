package com.ianblk.zianmobs.stats;

/** Contadores de un jugador. Mutable a propósito: se suman en memoria en cada golpe sin crear objetos. */
public final class PlayerStats {
 public long mobKills,bossKills,deaths,dungeonSeconds;
 public double damageDealt,damageTaken;
 public PlayerStats copy(){var c=new PlayerStats();c.mobKills=mobKills;c.bossKills=bossKills;c.deaths=deaths;c.dungeonSeconds=dungeonSeconds;c.damageDealt=damageDealt;c.damageTaken=damageTaken;return c;}
 /** Sanea lo leído del disco: nada negativo ni NaN. */
 PlayerStats clean(){mobKills=Math.max(0,mobKills);bossKills=Math.max(0,bossKills);deaths=Math.max(0,deaths);dungeonSeconds=Math.max(0,dungeonSeconds);damageDealt=ok(damageDealt);damageTaken=ok(damageTaken);return this;}
 private static double ok(double v){return Double.isFinite(v)&&v>0?v:0;}
}
