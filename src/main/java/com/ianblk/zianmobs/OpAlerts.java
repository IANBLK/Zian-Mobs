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
 /** Raises {@code key} once; later calls with the same key do nothing until {@link #clear}. */
 public static void raise(MinecraftServer server,String key,String langKey,String fallback,String detail){
  var message=Component.translatableWithFallback(langKey,fallback,detail).withStyle(ChatFormatting.RED);
  if(!record(key,message))return;
  if(server!=null)for(var p:server.getPlayerList().getPlayers())if(isOp(p))p.sendSystemMessage(message);
 }
 static boolean record(String key,Component message){return active.putIfAbsent(key,message)==null;}
 public static void clear(String key){active.remove(key);}
 public static void reset(){active.clear();}
}
