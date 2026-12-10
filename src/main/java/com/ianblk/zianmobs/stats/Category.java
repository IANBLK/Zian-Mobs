package com.ianblk.zianmobs.stats;

import java.util.Locale;
import java.util.function.ToLongFunction;

/** Categorías del ranking; {@code id} es la palabra del comando. */
public enum Category {
 KILLS("kills","Mobs matados",s->s.mobKills),BOSSES("jefes","Jefes matados",s->s.bossKills),DAMAGE("dano","Daño hecho",s->(long)s.damageDealt),TIME("tiempo","Tiempo en dungeon",s->s.dungeonSeconds),DEATHS("muertes","Muertes",s->s.deaths);
 public final String id,es;private final ToLongFunction<PlayerStats> value;
 Category(String id,String es,ToLongFunction<PlayerStats> value){this.id=id;this.es=es;this.value=value;}
 /** Clave de lang del nombre; {@code es} es el respaldo. */
 public String key(){return "message.zianmobs.stats.category."+id;}
 public long value(PlayerStats s){return value.applyAsLong(s);}
 public static Category of(String id){for(var c:values())if(c.id.equals(id.toLowerCase(Locale.ROOT)))return c;return null;}
}
