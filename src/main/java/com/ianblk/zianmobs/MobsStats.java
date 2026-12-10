package com.ianblk.zianmobs;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.ianblk.zianmobs.core.EncounterLedger.Phase;
import com.ianblk.zianmobs.permission.MobsPermissions;
import com.ianblk.zianmobs.stats.*;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.util.*;
import net.neoforged.bus.api.EventPriority;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.server.*;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Estadísticas por jugador de lo que ocurre con mobs de zona (etiqueta ZianMobsRun): sumas en memoria, escritura por lotes cada 60 s. */
public final class MobsStats {
 private static final String RUN="ZianMobsRun";
 private static final long CACHE_MS=5000;
 private record Cached(List<StatsStore.Row> rows,long at){}
 private final Zones zones;private StatsStore store;private int ticks;
 private final StatsHolograms holograms=new StatsHolograms();
 private final Map<String,Cached> cache=new HashMap<>();private final Map<UUID,Long> requests=new HashMap<>();
 private String confirmBy;private long confirmUntil;
 MobsStats(Zones zones){
  this.zones=zones;var bus=NeoForge.EVENT_BUS;
  bus.addListener((ServerStartedEvent e)->{try{store=new StatsStore(e.getServer().getWorldPath(LevelResource.ROOT).resolve("data/zianmobs/stats.json"),m->ZianMobs.LOGGER.warn("[stats] {}",m));}catch(RuntimeException error){store=null;ZianMobs.LOGGER.error("Estadísticas desactivadas; archivos conservados",error);}});
  bus.addListener((ServerStoppingEvent e)->{if(store!=null)store.flush();});
  bus.addListener((ServerStoppedEvent e)->{holograms.clear();store=null;cache.clear();requests.clear();});
  bus.addListener((net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent e)->requests.remove(e.getEntity().getUUID()));
  bus.addListener((net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent e)->{if(store!=null&&store.readOnly()&&e.getEntity() instanceof ServerPlayer p&&MobsPermissions.allows(p,"admin.stats"))p.sendSystemMessage(Component.translatableWithFallback("message.zianmobs.stats.readonly_warning","Las estadísticas están en solo lectura: revisa el log del servidor y el archivo world/data/zianmobs/stats.json").withStyle(net.minecraft.ChatFormatting.RED));});
  bus.addListener(this::tick);
  bus.addListener(EventPriority.LOWEST,(LivingDeathEvent e)->death(e));
  bus.addListener(this::damage);
  bus.addListener((net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e)->{if(!e.getLevel().isClientSide&&e.getEntity().getPersistentData().getBoolean(StatsHolograms.TAG)&&!holograms.owns(e.getEntity().getUUID()))e.setCanceled(true);});
 }
 StatsStore store(){return store;}
 private boolean ready(){return store!=null&&zones.ledger!=null&&zones.config!=null;}
 private static boolean tagged(Entity e){return e.getPersistentData().contains(RUN);}
 private static String dimension(ServerPlayer p){return p.serverLevel().dimension().location().toString();}
 /** Encuentro activo del que el jugador forma parte y cuya zona pisa ahora. */
 private boolean inEncounter(ServerPlayer p){
  for(var run:zones.ledger.all()){if(run.phase()!=Phase.ACTIVE||!run.players().contains(p.getUUID()))continue;var zone=zones.config.zones().get(run.zone());if(zone!=null&&zone.contains(dimension(p),p.getX(),p.getY(),p.getZ()))return true;}
  return false;
 }
 private void tick(ServerTickEvent.Post event){
  if(store==null||event.getServer()!=zones.server)return;
  ticks++;
  try{
   if(ticks%20==0&&ready())for(var p:event.getServer().getPlayerList().getPlayers())if(p.isAlive()&&!p.isSpectator()&&!p.isCreative()&&inEncounter(p))store.add(p.getUUID(),p.getGameProfile().getName(),0,0,0,1,0,0);
   try{if(ticks%100==0)holograms.update(event.getServer(),store,this::sorted,ticks%1200==0);}finally{if(ticks%1200==0)store.flushIfDirty();}
  }catch(RuntimeException error){ZianMobs.LOGGER.error("Fallo en las estadísticas; el servidor continúa",error);}
 }
 private void death(LivingDeathEvent e){
  if(!ready()||e.getEntity().level().isClientSide())return;
  if(e.isCanceled())return;var entity=e.getEntity();var attacker=e.getSource().getEntity();
  try{
   if(entity instanceof ServerPlayer player){if(attacker!=null&&tagged(attacker)||inEncounter(player))store.add(player.getUUID(),player.getGameProfile().getName(),0,0,1,0,0,0);return;}
   if(!(attacker instanceof ServerPlayer killer)||!(entity instanceof Mob mob)||!tagged(mob))return;
   var tag=mob.getPersistentData();var run=zones.ledger.get(tag.getString("ZianMobsZone"));
   if(run==null||!run.uuid().toString().equals(tag.getString(RUN)))return;
   for(var slot:run.spawns())if(slot.uuid().equals(mob.getUUID())){var spec=zones.config.mobs().get(slot.template());store.kill(killer.getUUID(),killer.getGameProfile().getName(),spec!=null&&spec.boss());return;}
  }catch(RuntimeException error){ZianMobs.LOGGER.error("No se pudo contar la muerte en las estadísticas",error);}
 }
 private void damage(LivingDamageEvent.Post e){
  float amount=e.getNewDamage();if(!Float.isFinite(amount)||amount<=0||store==null||e.getEntity().level().isClientSide())return;
  var attacker=e.getSource().getEntity();
  if(attacker instanceof ServerPlayer p){if(e.getEntity()!=p&&tagged(e.getEntity()))store.add(p.getUUID(),p.getGameProfile().getName(),0,0,0,0,amount,0);}
  else if(e.getEntity() instanceof ServerPlayer p&&attacker!=null&&tagged(attacker))store.add(p.getUUID(),p.getGameProfile().getName(),0,0,0,0,0,amount);
 }
 /** Orden completo con caché de 5 s: no se recalcula por tick ni por petición. */
 List<StatsStore.Row> sorted(Category category,boolean season){
  long now=System.currentTimeMillis();String key=category.id+(season?"s":"t");var hit=cache.get(key);
  if(hit!=null&&now-hit.at()<CACHE_MS)return hit.rows();
  var rows=store.sorted(category,season);cache.put(key,new Cached(rows,now));return rows;
 }
 private static char separator(){return ',';}
 /** Petición de la pestaña Top: id "categoria:alcance" (vacío = kills de la temporada). */
 void request(ServerPlayer p,String id){
  try{
   if(!MobsPermissions.allows(p,"top"))throw new Say("error.zianmobs.action_denied","Acción no permitida");
   if(store==null)throw new Say("message.zianmobs.stats.unavailable","Las estadísticas no están disponibles");
   long now=System.currentTimeMillis();if(now<requests.getOrDefault(p.getUUID(),0L))return;requests.put(p.getUUID(),now+150);
   String[] parts=id.split(":",-1);var category=parts[0].isEmpty()?Category.KILLS:Say.require(Category.of(parts[0]),"error.zianmobs.stats.category","Categoría desconocida: usa kills, jefes, dano, tiempo o muertes");
   boolean season=parts.length<2||parts[1].isEmpty()||parts[1].equals("season");
   if(parts.length>1&&!parts[1].isEmpty()&&!parts[1].equals("season")&&!parts[1].equals("total"))throw new Say("error.zianmobs.stats.scope","Alcance desconocido: usa temporada o total");
   var all=sorted(category,season);var view=new JsonObject();view.addProperty("section","top_stats");view.addProperty("category",category.id);view.addProperty("scope",season?"season":"total");view.addProperty("season",store.season());view.addProperty("admin",MobsPermissions.allows(p,"admin"));
   var rows=new JsonArray();for(int i=0;i<Math.min(10,all.size());i++){var r=all.get(i);var o=new JsonObject();o.addProperty("pos",i+1);o.addProperty("name",r.name());o.addProperty("value",r.value());o.addProperty("me",r.id().equals(p.getUUID()));rows.add(o);}view.add("rows",rows);
   int pos=0;for(int i=0;i<all.size();i++)if(all.get(i).id().equals(p.getUUID())){pos=i+1;break;}
   var mine=season?store.season(p.getUUID()):store.total(p.getUUID());var me=new JsonObject();me.addProperty("pos",pos);me.addProperty("name",p.getGameProfile().getName());me.addProperty("value",category.value(mine));view.add("me",me);
   MobsNetwork.send(p,new MobsNetwork.JsonView(view.toString()));
  }catch(Exception error){p.sendSystemMessage(Messages.format(Say.of(error,"message.zianmobs.stats.unavailable","Las estadísticas no están disponibles")));}
 }
 private static Component categoryName(Category c){return Component.translatableWithFallback(c.key(),c.es);}
 private static Component scopeName(boolean season){return season?Component.translatableWithFallback("message.zianmobs.stats.scope.season","Temporada"):Component.translatableWithFallback("message.zianmobs.stats.scope.total","Total");}
 private static Category category(CommandContext<CommandSourceStack> c){return Say.require(Category.of(StringArgumentType.getString(c,"categoria")),"error.zianmobs.stats.category","Categoría desconocida: usa kills, jefes, dano, tiempo o muertes");}
 private static boolean season(CommandContext<CommandSourceStack> c){String v=StringArgumentType.getString(c,"alcance").toLowerCase(Locale.ROOT);if(v.equals("temporada")||v.equals("season"))return true;if(v.equals("total"))return false;throw new Say("error.zianmobs.stats.scope","Alcance desconocido: usa temporada o total");}
 private interface Body{void run()throws Exception;}
 private int guard(CommandSourceStack source,Body body){try{if(store==null)throw new Say("message.zianmobs.stats.unavailable","Las estadísticas no están disponibles");body.run();return 1;}catch(Exception error){source.sendFailure(Say.of(error,"message.zianmobs.stats.unavailable","Las estadísticas no están disponibles"));return 0;}}
 private int open(CommandContext<CommandSourceStack> c,Category category,boolean season){return guard(c.getSource(),()->request(c.getSource().getPlayerOrException(),category.id+":"+(season?"season":"total")));}
 private static java.util.concurrent.CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestCategories(com.mojang.brigadier.suggestion.SuggestionsBuilder b){return SharedSuggestionProvider.suggest(Arrays.stream(Category.values()).map(x->x.id),b);}
 /** /zianmobs top [categoria] [temporada|total] */
 LiteralArgumentBuilder<CommandSourceStack> topCommand(){
  return Commands.literal("top").requires(s->MobsPermissions.allows(s,"top")).executes(c->open(c,Category.KILLS,true))
   .then(Commands.argument("categoria",StringArgumentType.word()).suggests((c,b)->suggestCategories(b)).executes(c->guard(c.getSource(),()->open(c,category(c),true)))
    .then(Commands.argument("alcance",StringArgumentType.word()).suggests((c,b)->SharedSuggestionProvider.suggest(List.of("temporada","total"),b)).executes(c->guard(c.getSource(),()->open(c,category(c),season(c))))));
 }
 /** /zianmobs stats ... (administración). */
 LiteralArgumentBuilder<CommandSourceStack> statsCommand(){
  return Commands.literal("stats").requires(s->MobsPermissions.allows(s,"admin.stats"))
   .then(Commands.literal("reset-temporada").executes(c->guard(c.getSource(),()->{writable();confirmBy=requester(c.getSource());confirmUntil=System.currentTimeMillis()+60000;c.getSource().sendSuccess(()->Component.translatableWithFallback("message.zianmobs.stats.reset.confirm","Esto cierra la temporada %s y empieza otra de cero; los totales no cambian y se guarda una copia. Repite con /zianmobs stats reset-temporada confirmar en menos de un minuto.",store.season()),false);}))
    .then(Commands.literal("confirmar").executes(c->guard(c.getSource(),()->reset(c.getSource())))))
   .then(Commands.literal("ver").then(Commands.argument("jugador",StringArgumentType.word()).suggests((c,b)->SharedSuggestionProvider.suggest(store==null?List.<String>of():store.names(),b)).executes(c->guard(c.getSource(),()->view(c.getSource(),StringArgumentType.getString(c,"jugador"))))))
   .then(Commands.literal("holograma")
    .then(Commands.literal("poner").then(Commands.argument("categoria",StringArgumentType.word()).suggests((c,b)->suggestCategories(b)).executes(c->guard(c.getSource(),()->place(c.getSource().getPlayerOrException(),category(c))))))
    .then(Commands.literal("quitar").executes(c->guard(c.getSource(),()->unplace(c.getSource().getPlayerOrException())))));
 }
 private static String requester(CommandSourceStack s){return s.getEntity()==null?"console":s.getEntity().getUUID().toString();}
 private void writable(){if(store.readOnly())throw new Say("error.zianmobs.stats.readonly","stats.json es de una versión futura o no se pudo leer: modo solo lectura, no se puede cambiar");}
 private void reset(CommandSourceStack source)throws Exception{
  writable();if(!requester(source).equals(confirmBy)||System.currentTimeMillis()>confirmUntil)throw new Say("error.zianmobs.stats.reset.unconfirmed","Primero usa /zianmobs stats reset-temporada y confirma en menos de un minuto");
  confirmBy=null;int opening=store.season();
  try{int closed=store.resetSeason(zones.server.getWorldPath(LevelResource.ROOT).resolve("data/zianmobs"));cache.clear();
   ZianMobs.LOGGER.info("[ZIAN-AUDIT] stats season reset closed={} by={} uuid={}",closed,source.getTextName(),source.getEntity()==null?"console":source.getEntity().getUUID());
   source.sendSuccess(()->Component.translatableWithFallback("message.zianmobs.stats.reset.done","Temporada %s cerrada y guardada en stats-season-%s.json. Empieza la temporada %s.",closed,closed,closed+1),true);
  }catch(java.io.IOException|IllegalStateException failure){ZianMobs.LOGGER.error("[ZIAN-AUDIT] stats season reset failed season={} by={}",opening,source.getTextName(),failure);throw new Say("message.zianmobs.stats.reset.failed","No se pudo reiniciar la temporada; no se ha cambiado nada: %s",String.valueOf(failure.getMessage()));}
 }
 private void view(CommandSourceStack source,String name)throws Exception{
  UUID id=null;var online=zones.server.getPlayerList().getPlayerByName(name);if(online!=null)id=online.getUUID();else id=store.find(name);
  if(id==null)throw new Say("error.zianmobs.stats.player","No hay estadísticas de %s",name);
  final UUID target=id;source.sendSuccess(()->Component.translatableWithFallback("message.zianmobs.stats.view.header","Estadísticas de %s · temporada %s",store.name(target),store.season()),false);
  for(boolean season:new boolean[]{true,false}){var s=season?store.season(target):store.total(target);source.sendSuccess(()->Component.translatableWithFallback("message.zianmobs.stats.view.line","%s · mobs %s · jefes %s · muertes %s · daño hecho %s · daño recibido %s · tiempo %s",scopeName(season),StatsFormat.number(s.mobKills,separator()),StatsFormat.number(s.bossKills,separator()),StatsFormat.number(s.deaths,separator()),StatsFormat.number((long)s.damageDealt,separator()),StatsFormat.number((long)s.damageTaken,separator()),StatsFormat.time(s.dungeonSeconds,separator())),false);}
 }
 private void place(ServerPlayer p,Category category){
  writable();if(store.holograms().size()>=StatsHolograms.MAX)throw new Say("error.zianmobs.stats.holo.limit","Máximo %s hologramas de ranking",StatsHolograms.MAX);
  String id=UUID.randomUUID().toString().substring(0,8);store.addHologram(new StatsStore.Hologram(id,dimension(p),p.getX(),p.getY()+1.5,p.getZ(),category.id));
  holograms.update(zones.server,store,this::sorted,true);
  p.sendSystemMessage(Component.translatableWithFallback("message.zianmobs.stats.holo.placed","Holograma de %s creado (%s).",categoryName(category),id));
 }
 private void unplace(ServerPlayer p){
  writable();String dim=dimension(p);StatsStore.Hologram best=null;double distance=Double.MAX_VALUE;
  for(var h:store.holograms()){if(!h.dimension().equals(dim))continue;double d=p.distanceToSqr(h.x(),h.y(),h.z());if(d<distance){distance=d;best=h;}}
  if(best==null)throw new Say("error.zianmobs.stats.holo.none","No hay hologramas de ranking en esta dimensión");
  store.removeHologram(best.id());holograms.remove(best.id());
  p.sendSystemMessage(Component.translatableWithFallback("message.zianmobs.stats.holo.removed","Holograma %s eliminado.",best.id()));
 }
}
