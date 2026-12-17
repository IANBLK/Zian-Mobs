package com.ianblk.zianmobs;
import java.util.*;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** Blocking conditions that must not stay only in the log: each one is shown once to the OPs online and to every OP who joins later. Server thread only. */
public final class OpAlerts {
 private static final Map<String,Component> active=new LinkedHashMap<>();
 private OpAlerts(){}
 static void register(){NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent e)->{if(e.getEntity() instanceof ServerPlayer p&&isOp(p))for(var message:List.copyOf(active.values()))p.sendSystemMessage(message);});}
 static boolean isOp(ServerPlayer p){return com.ianblk.zianmobs.permission.MobsPermissions.allows(p,"admin");}
 private static final Map<String,String> FALLBACK=Map.of(
  "message.zianmobs.alert.models_not_seeded","Zian Mobs: no se añadieron el Súcubo ni el Esqueleto del Viajero Muerto porque se alcanzó el límite de %s mobs.",
  "message.zianmobs.alert.seed_marks_corrupt","Zian Mobs: model-mobs-seeded.json está dañado (%s). No se añadieron plantillas de mobs en este arranque y el archivo no se tocó; corrígelo o bórralo.",
  "message.zianmobs.alert.bosses_not_seeded","Zian Mobs: no se añadieron Morghul, Frostmaw ni Zelvadia porque se alcanzó el límite de %s mobs.",
  "message.zianmobs.alert.zones_unavailable","Zian Mobs: las zonas están desactivadas (%s). Revisa el registro del servidor; los archivos se conservaron.",
  "message.zianmobs.alert.journal_full","Zian Mobs: el diario de premios no admite más reclamaciones (%s). Los objetos de los mobs no se borran hasta que se resuelva.",
  "message.zianmobs.alert.zone_no_room","Zian Mobs: una criatura no cabe en su zona con su tamaño (%s; alto×ancho de la criatura / de la zona). Sube la altura de la zona o baja el tamaño en Criaturas → Combate.",
  "message.zianmobs.alert.zone_review","Zian Mobs: la zona %s está en revisión. Comprueba los premios y cancélala desde la administración.",
  "message.zianmobs.alert.companions_unavailable","Zian Mobs: los compañeros están desactivados (%s). Revisa el registro del servidor.",
  "message.zianmobs.alert.companions_write","Zian Mobs: no se pudo guardar companions.json (%s). Se reintentará cada 30 segundos; revisa el disco.");
 /** Raises {@code key} once; later calls with the same key do nothing until {@link #clear}. */
 public static void raise(MinecraftServer server,String key,String langKey,String detail){
  var message=Component.translatableWithFallback(langKey,FALLBACK.get(langKey),detail).withStyle(ChatFormatting.RED);
  if(!record(key,message))return;
  if(server!=null)for(var p:server.getPlayerList().getPlayers())if(isOp(p))p.sendSystemMessage(message);
 }
 static boolean record(String key,Component message){return active.putIfAbsent(key,message)==null;}
 public static boolean active(String key){return active.containsKey(key);}
 public static void clear(String key){active.remove(key);}
 public static void reset(){active.clear();}
}
