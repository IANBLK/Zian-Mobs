package com.ianblk.zianmobs.permission;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
public final class MobsPermissions {
 private MobsPermissions(){}
 public static boolean allows(ServerPlayer p,String action){return allows(p.createCommandSourceStack(),action);}
 public static boolean allows(CommandSourceStack source,String action){return allows(source,action,2);}
 /** Igual, pero sin LuckPerms hace falta OP de este nivel (el almacenamiento pide 3). */
 public static boolean allows(CommandSourceStack source,String action,int opLevel){
  if(source.getPlayer()==null)return source.hasPermission(opLevel);
  return decide(action,node->LuckPermsLookup.lookup(source.getPlayer(),node),node->LuckPermsLookup.lookupExact(source.getPlayer(),node),()->source.hasPermission(opLevel));
 }
 interface Lookup{LuckPermsLookup.Decision get(String node)throws Exception;}
 static boolean decide(String action,Lookup plain,java.util.function.BooleanSupplier op){return decide(action,plain,plain,op);}
 /** Administrative nodes use {@code exact}: a wildcard TRUE never grants them. */
 static boolean decide(String action,Lookup plain,Lookup exact,java.util.function.BooleanSupplier op){
  Lookup lookup=action.equals("admin")||action.startsWith("admin.")?exact:plain;
  try{
   var specific=lookup.get("zianmobs."+action);
   if(specific==LuckPermsLookup.Decision.FALSE)return false;
   if(action.startsWith("admin.")){
    var parent=lookup.get("zianmobs.admin");
    if(parent==LuckPermsLookup.Decision.FALSE)return false;
    if(specific==LuckPermsLookup.Decision.TRUE||parent==LuckPermsLookup.Decision.TRUE)return true;
   }else if(specific==LuckPermsLookup.Decision.TRUE)return true;
   return publicAction(action)||op.getAsBoolean();
  }catch(Exception|LinkageError unavailable){return false;}
 }
 public static boolean publicAction(String action){return action.equals("companions.open")||action.equals("loot")||action.equals("top");}
}
