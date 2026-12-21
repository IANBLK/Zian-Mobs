package com.ianblk.zianmobs.storage;

import com.ianblk.zianmobs.permission.MobsPermissions;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** /zianstorage como en RCT y Utilities: estado del SQLite y retención. Permiso zianmobs.admin.storage, o OP 3 sin LuckPerms. */
@EventBusSubscriber(modid="zianmobs")
public final class StorageHooks {
 private static final org.slf4j.Logger LOGGER=org.slf4j.LoggerFactory.getLogger("ZianStorage");
 private StorageHooks(){}

 @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent event){track(event);}
 @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent event){track(event);}
 private static void track(PlayerEvent event){
  if(event.getEntity() instanceof ServerPlayer player)try{StorageFiles.touchOwner(player.server.getWorldPath(LevelResource.ROOT),player.getUUID());}
  catch(Exception error){LOGGER.error("SQLite activity tracking unavailable; cleanup will remain conservative",error);}
 }

 static boolean allowed(CommandSourceStack source){return MobsPermissions.allows(source,"admin.storage",3);}

 @SubscribeEvent public static void commands(RegisterCommandsEvent event){
  var command=Commands.literal(StorageFiles.MOD).requires(StorageHooks::allowed);
  command.then(Commands.literal("status").executes(c->{
   try{String status=StorageFiles.status(c.getSource().getServer().getWorldPath(LevelResource.ROOT));c.getSource().sendSuccess(()->Component.literal(status),false);return 1;}
   catch(Exception error){c.getSource().sendFailure(Component.translatableWithFallback("command.zianmobs.storage.unavailable","Almacenamiento no disponible").withStyle(ChatFormatting.RED));return 0;}
  }));
  command.then(Commands.literal("retention").then(Commands.argument("historyDays",IntegerArgumentType.integer(7,3650)).then(Commands.argument("inactiveDays",IntegerArgumentType.integer(1,3650)).executes(c->{
   try{
    StorageRetention.save(c.getSource().getServer().getWorldPath(LevelResource.ROOT).resolve("zian-storage"),IntegerArgumentType.getInteger(c,"historyDays"),IntegerArgumentType.getInteger(c,"inactiveDays"));
    c.getSource().sendSuccess(()->Component.translatableWithFallback("command.zianmobs.storage.retention","Retención guardada para %s. La limpieza se ejecuta con el servidor detenido y respaldo.",StorageFiles.MOD).withStyle(ChatFormatting.GREEN),false);return 1;
   }catch(Exception error){c.getSource().sendFailure(Component.translatableWithFallback("command.zianmobs.storage.config_failed","No se pudo guardar la configuración de almacenamiento. Revisa que SQLite esté activado.").withStyle(ChatFormatting.RED));return 0;}
  }))));
  event.getDispatcher().register(Commands.literal("zianstorage").requires(source->{var node=event.getDispatcher().getRoot().getChild("zianstorage");return node!=null&&node.getChildren().stream().anyMatch(child->child.canUse(source));}).then(command));
 }
}
