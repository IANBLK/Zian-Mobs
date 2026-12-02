package com.ianblk.zianmobs.permission;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
public final class MobsPermissions {
 private MobsPermissions(){}
 public static boolean allows(ServerPlayer p,String action){return allows(p.createCommandSourceStack(),action);}
 public static boolean allows(CommandSourceStack source,String action){
  if(source.getPlayer()==null)return source.hasPermission(2);
  return decide(action,node->LuckPermsLookup.lookup(source.getPlayer(),node),()->source.hasPermission(2));
 }
 interface Lookup{LuckPermsLookup.Decision get(String node)throws Exception;}
 /** A node that cannot exist explicitly; if it resolves TRUE, a wildcard (`*`, `zianmobs.*`) is granting. */
 static String probe(String node){int dot=node.lastIndexOf('.');return (dot<0?"":node.substring(0,dot+1))+"zian-wildcard-probe";}
 /** A TRUE that a wildcard could also produce does not count for administrative nodes. */
 static LuckPermsLookup.Decision withoutWildcard(LuckPermsLookup.Decision decision,LuckPermsLookup.Decision probe){return decision==LuckPermsLookup.Decision.TRUE&&probe==LuckPermsLookup.Decision.TRUE?LuckPermsLookup.Decision.UNDEFINED:decision;}
 static boolean decide(String action,Lookup plain,java.util.function.BooleanSupplier op){
  Lookup lookup=action.equals("admin")||action.startsWith("admin.")?node->withoutWildcard(plain.get(node),plain.get(probe(node))):plain;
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
 public static boolean publicAction(String action){return action.equals("companions.open")||action.equals("loot");}
}
