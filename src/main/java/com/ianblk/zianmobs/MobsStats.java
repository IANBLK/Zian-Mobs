package com.ianblk.zianmobs;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.ianblk.zianmobs.core.EncounterLedger.Phase;
import com.ianblk.zianmobs.permission.MobsPermissions;
import com.ianblk.zianmobs.stats.*;
import com.mojang.brigadier.arguments.DoubleArgumentType;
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
    .then(Commands.literal("poner").requires(s->MobsPermissions.allows(s,"admin.stats")).then(Commands.argument("categoria",StringArgumentType.word()).suggests((c,b)->suggestCategories(b)).executes(c->guard(c.getSource(),()->place(c.getSource().getPlayerOrException(),category(c),null)))
     .then(Commands.argument("nombre",StringArgumentType.word()).executes(c->guard(c.getSource(),()->place(c.getSource().getPlayerOrException(),category(c),StringArgumentType.getString(c,"nombre")))))))
    .then(Commands.literal("quitar").requires(s->MobsPermissions.allows(s,"admin.stats")).executes(c->guard(c.getSource(),()->askRemove(c.getSource().getPlayerOrException(),nearest(c.getSource().getPlayerOrException()))))
     .then(holoArg().executes(c->guard(c.getSource(),()->askRemove(c.getSource().getPlayerOrException(),named(c)))).then(Commands.literal("confirmar").executes(c->guard(c.getSource(),()->unplace(c.getSource().getPlayerOrException(),named(c)))))))
    .then(Commands.literal("mover").requires(s->MobsPermissions.allows(s,"admin.stats")).executes(c->guard(c.getSource(),()->move(c.getSource().getPlayerOrException(),nearest(c.getSource().getPlayerOrException()))))
     .then(holoArg().executes(c->guard(c.getSource(),()->move(c.getSource().getPlayerOrException(),named(c))))))
    .then(Commands.literal("ajustar").requires(s->MobsPermissions.allows(s,"admin.stats")).then(Commands.argument("dx",DoubleArgumentType.doubleArg(-64,64)).then(Commands.argument("dy",DoubleArgumentType.doubleArg(-64,64)).then(Commands.argument("dz",DoubleArgumentType.doubleArg(-64,64)).executes(c->guard(c.getSource(),()->{var p=c.getSource().getPlayerOrException();adjust(p,nearest(p),DoubleArgumentType.getDouble(c,"dx"),DoubleArgumentType.getDouble(c,"dy"),DoubleArgumentType.getDouble(c,"dz"));}))
     .then(holoArg().executes(c->guard(c.getSource(),()->adjust(c.getSource().getPlayerOrException(),named(c),DoubleArgumentType.getDouble(c,"dx"),DoubleArgumentType.getDouble(c,"dy"),DoubleArgumentType.getDouble(c,"dz")))))))))
    .then(Commands.literal("ir").requires(s->MobsPermissions.allows(s,"admin.stats")).then(holoArg().executes(c->guard(c.getSource(),()->{var p=c.getSource().getPlayerOrException();var h=named(c);hologramOp(p,h.id(),"goto");}))))
    .then(Commands.literal("categoria").requires(s->MobsPermissions.allows(s,"admin.stats")).then(holoArg().then(Commands.argument("categoria",StringArgumentType.word()).suggests((c,b)->suggestCategories(b)).executes(c->guard(c.getSource(),()->{var p=c.getSource().getPlayerOrException();writable();var h=named(c);var cat=category(c);hologramOp(p,h.id(),"cat:"+cat.id);p.sendSystemMessage(Component.translatableWithFallback("message.zianmobs.stats.holo.category","Holograma %s ahora muestra %s.",h.id(),categoryName(cat)));})))))
    .then(Commands.literal("lista").requires(s->MobsPermissions.allows(s,"admin.stats")).executes(c->guard(c.getSource(),()->list(c.getSource().getPlayerOrException())))));
 }
 private com.mojang.brigadier.builder.RequiredArgumentBuilder<CommandSourceStack,String> holoArg(){
  return Commands.argument("holograma",StringArgumentType.word()).suggests((c,b)->{if(store!=null)for(var h:store.holograms())if(h.id().startsWith(b.getRemainingLowerCase()))b.suggest(h.id(),Component.literal(h.category()+" · "+h.dimension()+" · "+String.format(Locale.ROOT,"%.1f, %.1f, %.1f",h.x(),h.y(),h.z())));return b.buildFuture();});
 }
 private StatsStore.Hologram named(CommandContext<CommandSourceStack> c){return find(StringArgumentType.getString(c,"holograma"));}
 private StatsStore.Hologram find(String name){for(var h:store.holograms())if(h.id().equalsIgnoreCase(name))return h;throw new Say("error.zianmobs.stats.holo.unknown_name","No existe el holograma %s: mira los nombres con /zianmobs stats holograma lista",name);}
 private void move(ServerPlayer p,StatsStore.Hologram h){writable();hologramOp(p,h.id(),"here");moved(p,h.id());}
 private void adjust(ServerPlayer p,StatsStore.Hologram h,double dx,double dy,double dz){writable();relocate(p,h,h.dimension(),h.x()+dx,h.y()+dy,h.z()+dz);moved(p,h.id());}
 private void askRemove(ServerPlayer p,StatsStore.Hologram h){
  p.sendSystemMessage(Component.translatableWithFallback("message.zianmobs.stats.holo.remove.confirm","¿Quitar el holograma %s? %s",Component.literal(h.id()).withStyle(net.minecraft.ChatFormatting.GOLD),button("message.zianmobs.stats.holo.button.confirm","[Confirmar]","/zianmobs stats holograma quitar "+h.id()+" confirmar",net.minecraft.ChatFormatting.RED)));
 }
 private static Component button(String key,String fallback,String command,net.minecraft.ChatFormatting color){return Component.translatableWithFallback(key,fallback).withStyle(s->s.withColor(color).withClickEvent(new net.minecraft.network.chat.ClickEvent(net.minecraft.network.chat.ClickEvent.Action.RUN_COMMAND,command)));}
 private void list(ServerPlayer p){
  var all=store.holograms();if(all.isEmpty()){p.sendSystemMessage(Component.translatableWithFallback("message.zianmobs.stats.holo.list.empty","No hay hologramas de ranking."));return;}
  String dim=dimension(p);
  for(var h:all){
   Component distance=h.dimension().equals(dim)?Component.literal(Math.round(Math.sqrt(p.distanceToSqr(h.x(),h.y(),h.z())))+" m"):Component.translatableWithFallback("message.zianmobs.stats.holo.list.other_dim","otra dimensión");
   var cat=Category.of(h.category());var line=Component.translatableWithFallback("message.zianmobs.stats.holo.list.line","%s · %s · %s · %s · %s",Component.literal(h.id()).withStyle(net.minecraft.ChatFormatting.GOLD),cat==null?Component.literal(h.category()):categoryName(cat),h.dimension(),String.format(Locale.ROOT,"%.1f, %.1f, %.1f",h.x(),h.y(),h.z()),distance);
   line.append(Component.literal(" ")).append(button("message.zianmobs.stats.holo.button.go","[Ir]","/zianmobs stats holograma ir "+h.id(),net.minecraft.ChatFormatting.GREEN)).append(Component.literal(" ")).append(button("message.zianmobs.stats.holo.button.bring","[Traer]","/zianmobs stats holograma mover "+h.id(),net.minecraft.ChatFormatting.AQUA)).append(Component.literal(" ")).append(button("message.zianmobs.stats.holo.button.remove","[Quitar]","/zianmobs stats holograma quitar "+h.id(),net.minecraft.ChatFormatting.RED));
   p.sendSystemMessage(line);
  }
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
 private void place(ServerPlayer p,Category category,String requested){
  writable();if(store.holograms().size()>=StatsHolograms.MAX)throw new Say("error.zianmobs.stats.holo.limit","Máximo %s hologramas de ranking",StatsHolograms.MAX);double[] at=clear(spot(p),dimension(p),null);
  var taken=new HashSet<String>();for(var h:store.holograms())taken.add(h.id());
  String id=requested==null?StatsStore.uniqueName(category.id,taken):requested.toLowerCase(Locale.ROOT);
  if(!StatsStore.validName(id))throw new Say("error.zianmobs.stats.holo.name","Nombre no válido: usa solo a-z, 0-9, _ y - (máximo 24 caracteres)");
  if(taken.contains(id))throw new Say("error.zianmobs.stats.holo.name_taken","Ya existe un holograma llamado %s",id);
  store.addHologram(new StatsStore.Hologram(id,dimension(p),at[0],at[1],at[2],category.id));
  holograms.update(zones.server,store,this::sorted,true);audit("place",store.holograms().getLast(),p);
  p.sendSystemMessage(Component.translatableWithFallback("message.zianmobs.stats.holo.placed","Holograma de %s creado (%s).",categoryName(category),id));
 }
 private void unplace(ServerPlayer p,StatsStore.Hologram best){
  writable();
  store.removeHologram(best.id());holograms.remove(best.id());audit("remove",best,p);
  p.sendSystemMessage(Component.translatableWithFallback("message.zianmobs.stats.holo.removed","Holograma %s eliminado.",best.id()));
 }
 private static String who(ServerPlayer p){return p.getGameProfile().getName()+" uuid="+p.getUUID();}
 private static void audit(String what,StatsStore.Hologram h,ServerPlayer p){ZianMobs.LOGGER.info("[ZIAN-AUDIT] stats hologram {} id={} dim={} at={},{},{} category={} by={}",what,h.id(),h.dimension(),h.x(),h.y(),h.z(),h.category(),who(p));}
 /** El holograma más cercano al jugador en su dimensión. */
 private StatsStore.Hologram nearest(ServerPlayer p){
  String dim=dimension(p);StatsStore.Hologram best=null;double distance=Double.MAX_VALUE;
  for(var h:store.holograms()){if(!h.dimension().equals(dim))continue;double d=p.distanceToSqr(h.x(),h.y(),h.z());if(d<distance){distance=d;best=h;}}
  if(best==null)throw new Say("error.zianmobs.stats.holo.none","No hay hologramas de ranking en esta dimensión");
  return best;
 }
 private StatsStore.Hologram holo(String id){for(var h:store.holograms())if(h.id().equals(id))return h;throw new Say("error.zianmobs.stats.holo.unknown","Ese holograma ya no existe");}
 /** Un bloque por encima del bloque que mira el jugador (a 6 o menos); si no mira ninguno, donde está. */
 /** Sube el punto lo que haga falta para no taparse con otro holograma del ranking (cada uno ocupa ~2,5 bloques de alto). */
 private double[] clear(double[] at,String dim,String self){
  for(int guard=0;guard<16;guard++){boolean hit=false;for(var o:store.holograms())if(!o.id().equals(self)&&o.dimension().equals(dim)&&Math.abs(o.x()-at[0])<2&&Math.abs(o.z()-at[2])<2&&Math.abs(o.y()-at[1])<2.5){at[1]=o.y()+2.5;hit=true;}if(!hit)break;}
  return at;
 }
 private static double[] spot(ServerPlayer p){
  if(p.pick(6.0,1.0F,false) instanceof net.minecraft.world.phys.BlockHitResult hit&&hit.getType()==net.minecraft.world.phys.HitResult.Type.BLOCK){var pos=hit.getBlockPos();return new double[]{pos.getX()+0.5,pos.getY()+1.5,pos.getZ()+0.5};}
  return new double[]{p.getX(),p.getY()+1.5,p.getZ()};
 }
 /** Cambia la posición guardada y mueve la entidad al momento (sin recrearla salvo que cambie de dimensión). */
 /** Two free blocks with ground below, 2 blocks south of the hologram (facing it), searching a few blocks up and down. */
 private static net.minecraft.world.phys.Vec3 standNear(ServerPlayer p,net.minecraft.server.level.ServerLevel level,StatsStore.Hologram h){
  double x=h.x(),z=h.z()+2;int base=(int)Math.floor(h.y()-1.5);var dims=p.getDimensions(net.minecraft.world.entity.Pose.STANDING);
  for(int d=0;d<=8;d++)for(int sign:new int[]{-1,1}){if(d==0&&sign==1)continue;int y=base+sign*d;if(y<level.getMinBuildHeight()||y+2>level.getMaxBuildHeight())continue;var box=dims.makeBoundingBox(x,y,z);
   if(level.getWorldBorder().isWithinBounds(box)&&level.noCollision(p,box)&&!level.noCollision(p,box.move(0,-0.2,0)))return new net.minecraft.world.phys.Vec3(x,y,z);}
  return null;
 }
 private void relocate(ServerPlayer p,StatsStore.Hologram h,String dim,double x,double y,double z){
  var location=net.minecraft.resources.ResourceLocation.tryParse(dim);var level=location==null?null:zones.server.getLevel(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION,location));
  if(level==null||!Double.isFinite(x+y+z)||y<level.getMinBuildHeight()||y>level.getMaxBuildHeight()+16||!level.getWorldBorder().isWithinBounds(x,z))throw new Say("error.zianmobs.stats.holo.range","Esa posición queda fuera del mundo");
  var next=new StatsStore.Hologram(h.id(),dim,x,y,z,h.category());
  if(!store.updateHologram(h.id(),old->next))throw new Say("error.zianmobs.stats.holo.unknown","Ese holograma ya no existe");
  holograms.moved(h.id(),dim.equals(h.dimension()),x,y,z);holograms.update(zones.server,store,this::sorted,false);audit("move",next,p);
 }
 private void moved(ServerPlayer p,String id){var h=holo(id);p.sendSystemMessage(Component.translatableWithFallback("message.zianmobs.stats.holo.moved","Holograma %s movido a %s, %s, %s.",id,String.format(Locale.ROOT,"%.1f",h.x()),String.format(Locale.ROOT,"%.1f",h.y()),String.format(Locale.ROOT,"%.1f",h.z())));}
 /** Operaciones del panel: here, up, down, n, s, e, w (pasos de 0,5), goto, remove, cat:&lt;categoria&gt;. */
 private void hologramOp(ServerPlayer p,String id,String op){
  var h=holo(id);
  switch(op){
   case "here"->{double[] at=clear(spot(p),dimension(p),h.id());relocate(p,h,dimension(p),at[0],at[1],at[2]);}
   case "up"->relocate(p,h,h.dimension(),h.x(),h.y()+0.5,h.z());
   case "down"->relocate(p,h,h.dimension(),h.x(),h.y()-0.5,h.z());
   case "n"->relocate(p,h,h.dimension(),h.x(),h.y(),h.z()-0.5);
   case "s"->relocate(p,h,h.dimension(),h.x(),h.y(),h.z()+0.5);
   case "e"->relocate(p,h,h.dimension(),h.x()+0.5,h.y(),h.z());
   case "w"->relocate(p,h,h.dimension(),h.x()-0.5,h.y(),h.z());
   case "goto"->{var location=net.minecraft.resources.ResourceLocation.tryParse(h.dimension());var level=location==null?null:zones.server.getLevel(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION,location));if(level==null)throw new Say("error.zianmobs.stats.holo.range","Esa posición queda fuera del mundo");var spot=standNear(p,level,h);if(spot==null)throw new Say("error.zianmobs.stats.holo.no_spot","No hay sitio seguro junto al holograma; acércate a pie");p.teleportTo(level,spot.x,spot.y,spot.z,180,0);audit("goto",h,p);}
   case "remove"->{store.removeHologram(id);holograms.remove(id);audit("remove",h,p);}
   default->{
    if(!op.startsWith("cat:"))throw new Say("error.zianmobs.stats.holo.op","Acción desconocida");
    var category=Say.require(Category.of(op.substring(4)),"error.zianmobs.stats.category","Categoría desconocida: usa kills, jefes, dano, tiempo o muertes");
    var next=new StatsStore.Hologram(h.id(),h.dimension(),h.x(),h.y(),h.z(),category.id);store.updateHologram(id,old->next);holograms.update(zones.server,store,this::sorted,true);audit("category",next,p);
   }
  }
 }
 /** Panel «Hologramas del ranking»: id vacío = solo abrir; "id|op" = hacer la operación y reabrir con ese holograma elegido. */
 void hologramRequest(ServerPlayer p,String raw){
  try{
   if(!MobsPermissions.allows(p,"admin.stats"))throw new Say("error.zianmobs.action_denied","Acción no permitida");
   if(store==null)throw new Say("message.zianmobs.stats.unavailable","Las estadísticas no están disponibles");
   long now=System.currentTimeMillis();if(now<requests.getOrDefault(p.getUUID(),0L))return;requests.put(p.getUUID(),now+100);
   String[] parts=raw.split("\\|",2);String id=parts[0],op=parts.length>1?parts[1]:"";
   if(!op.isEmpty()){if(!op.equals("goto"))writable();hologramOp(p,id,op);}
   var view=new JsonObject();view.addProperty("section","holograms");view.addProperty("selected",op.equals("remove")?"":id);view.addProperty("max",StatsHolograms.MAX);
   var rows=new JsonArray();String dim=dimension(p);
   for(var h:store.holograms()){var o=new JsonObject();o.addProperty("id",h.id());o.addProperty("category",h.category());o.addProperty("dimension",h.dimension());o.addProperty("x",h.x());o.addProperty("y",h.y());o.addProperty("z",h.z());o.addProperty("distance",h.dimension().equals(dim)?Math.sqrt(p.distanceToSqr(h.x(),h.y(),h.z())):-1);rows.add(o);}
   view.add("rows",rows);MobsNetwork.send(p,new MobsNetwork.JsonView(view.toString()));
  }catch(Exception error){p.sendSystemMessage(Messages.format(Say.of(error,"message.zianmobs.stats.unavailable","Las estadísticas no están disponibles")));}
 }
 /** Solo para la smoke: crea un holograma, lo mueve y comprueba lo guardado en disco. */
 void smokeHologram(ServerPlayer p){
  if(store==null)throw new IllegalStateException("stats store missing");
  place(p,Category.KILLS,null);var h=store.holograms().getLast();hologramOp(p,h.id(),"up");hologramOp(p,h.id(),"e");store.flush();
  var disk=new StatsStore(zones.server.getWorldPath(LevelResource.ROOT).resolve("data/zianmobs/stats.json"),m->{}).holograms().stream().filter(x->x.id().equals(h.id())).findFirst().orElseThrow();
  if(disk.y()!=h.y()+0.5||disk.x()!=h.x()+0.5||disk.z()!=h.z())throw new IllegalStateException("hologram move not saved");
  hologramOp(p,h.id(),"remove");if(store.holograms().stream().anyMatch(x->x.id().equals(h.id())))throw new IllegalStateException("hologram not removed");
  /* por nombre: mover uno que NO es el más cercano */
  place(p,Category.DEATHS,"smoke-near");place(p,Category.KILLS,"smoke-far");var far=find("smoke-far");relocate(p,far,far.dimension(),far.x()+30,far.y(),far.z());
  var near=find("smoke-near");if(nearest(p).id().equals("smoke-far"))throw new IllegalStateException("smoke setup: far is nearest");
  far=find("smoke-far");adjust(p,far,0,2,0);var after=find("smoke-far");var nearAfter=find("smoke-near");
  if(after.y()!=far.y()+2||nearAfter.x()!=near.x()||nearAfter.y()!=near.y()||nearAfter.z()!=near.z())throw new IllegalStateException("hologram adjust by name hit the wrong one");
  if(!StatsStore.uniqueName("kills",store.holograms().stream().map(StatsStore.Hologram::id).toList()).equals("kills-1"))throw new IllegalStateException("unique name");
  hologramOp(p,"smoke-far","remove");hologramOp(p,"smoke-near","remove");
 }
}
