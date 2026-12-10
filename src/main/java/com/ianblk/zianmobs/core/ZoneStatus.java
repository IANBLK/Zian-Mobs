package com.ianblk.zianmobs.core;

import com.ianblk.zianmobs.core.Definitions.ZoneSpec;
import com.ianblk.zianmobs.core.EncounterLedger.*;
import java.util.List;

/** Shared public wording. All countdowns use persisted deadlines, never a reset on startup. */
public final class ZoneStatus {
 public static String countdown(long millis){long seconds=millis<=0?0:1+(millis-1)/1000;return seconds>=3600?seconds/3600+" h "+seconds%3600/60+" min":seconds>=60?seconds/60+" min "+seconds%60+" s":seconds+" s";}
 /** Estado con clave de lang, español de respaldo (formato %s) y argumentos; text() lo da ya formateado en español. */
 public record Line(String key,String es,List<?> args){public String text(){return String.format(es,args.stream().map(a->a instanceof Line nested?nested.text():a).toArray());}}
 private static Line line(String key,String es,Object... args){return new Line("zone.zianmobs.status."+key,es,List.of(args));}
 public static Line line(ZoneSpec zone,Run run,long now,boolean enabled){
  if(!zone.enabled())return line("disabled","Zona desactivada");
  if(!enabled)return line("paused","Apariciones pausadas");
  if(run==null)return line("ready","Zona lista · entra para comenzar");
  return switch(run.phase()){
   case ACTIVE->line("active","%s · quedan %s criaturas",zone.stageLine(run.wave()),""+run.spawns().stream().filter(s->!s.defeated()).count());
   case WAITING->line("waiting","%s en %s",zone.stageLine(run.wave()+1),countdown(run.readyAt()-now));
   case COMPLETE,CANCELLED->run.readyAt()>now?line("cooldown","Zona lista en %s",countdown(run.readyAt()-now)):line("ready","Zona lista · entra para comenzar");
   case REVIEW->line("review","Zona en revisión · avisa al administrador");
  };
 }
 /** Estado de la ficha de zona en el editor, en una línea clara. {@code stopped}: hay una alerta de «una criatura no cabe» activa. */
 public static Line header(ZoneSpec zone,Run run,long now,boolean enabled,boolean stopped){
  if(stopped)return line("hdr_stopped","Parada: una criatura no cabe. Sube la altura de la zona o baja su tamaño.");
  if(!zone.enabled())return line("hdr_disabled","Estado: desactivada");
  if(!enabled)return line("hdr_paused","Estado: pausada (zonas desactivadas en Ajustes)");
  if(run==null)return line("hdr_ready","Estado: lista, esperando jugadores");
  return switch(run.phase()){
   case ACTIVE,WAITING->line("hdr_running","En curso: %s",line(zone,run,now,true));
   case COMPLETE,CANCELLED->run.readyAt()>now?line("hdr_cooldown","Estado: lista en %s",countdown(run.readyAt()-now)):line("hdr_ready","Estado: lista, esperando jugadores");
   case REVIEW->line("hdr_review","En revisión: comprueba los premios pendientes y cancela el encuentro");
  };
 }
 public static String text(ZoneSpec zone,Run run,long now,boolean enabled){return line(zone,run,now,enabled).text();}
 private ZoneStatus(){}
}
