package com.ianblk.zianmobs;

import com.ianblk.zianmobs.core.AtomicJson;
import com.ianblk.zianmobs.stats.*;
import java.util.*;
import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;

/** Hologramas del ranking (top 5 de la temporada). Se guardan en stats.json y la entidad no se guarda: se recrea cuando su chunk está cargado. */
public final class StatsHolograms {
 public static final String TAG="ZianMobsTop";
 public static final int MAX=16,ROWS=5;
 private final Map<String,ZoneHolograms.Label> displays=new HashMap<>();
 private final Set<String> warned=new HashSet<>();
 public boolean owns(UUID uuid){return displays.values().stream().anyMatch(e->e.getUUID().equals(uuid));}
 public void clear(){displays.values().forEach(net.minecraft.world.entity.Entity::discard);displays.clear();}
 public void remove(String id){var d=displays.remove(id);if(d!=null)d.discard();}
 /** Mueve la entidad ya creada a su nueva posición; si cambia de dimensión la descarta y {@link #update} la crea en la nueva. */
 public void moved(String id,boolean sameDimension,double x,double y,double z){var d=displays.get(id);if(d==null)return;if(!sameDimension||d.isRemoved()){remove(id);return;}d.moveTo(x,y,z,0,0);}
 static String text(Category category,List<StatsStore.Row> rows,int season){
  var parts=new ArrayList<Object>();
  parts.add(Map.of("translate","message.zianmobs.stats.holo.title","fallback","Top · %s · temporada %s","with",List.of(Map.of("translate",category.key(),"fallback",category.es),String.valueOf(season)),"color","gold","bold",true));
  if(rows.isEmpty())parts.add(Map.of("text","\n","extra",List.of(Map.of("translate","message.zianmobs.stats.holo.empty","fallback","Todavía no hay datos","color","gray"))));
  for(int i=0;i<Math.min(ROWS,rows.size());i++){var r=rows.get(i);parts.add(Map.of("text","\n"+(i+1)+". "+r.name()+" · "+StatsFormat.value(category,r.value(),'.'),"color",i==0?"yellow":"white"));}
  return AtomicJson.GSON.toJson(Map.of("text","","extra",parts));
 }
 /** Crea las entidades que falten (chunk cargado) y, con {@code refresh} o al crearlas, reescribe el texto. */
 public void update(MinecraftServer server,StatsStore store,BiFunction<Category,Boolean,List<StatsStore.Row>> rows,boolean refresh){
  var wanted=new HashSet<String>();
  for(var spec:store.holograms()){
   var category=Category.of(spec.category());
   var location=net.minecraft.resources.ResourceLocation.tryParse(spec.dimension());
   if(location==null){if(!warned.contains(spec.id())){warned.add(spec.id());ZianMobs.LOGGER.warn("[stats] holograma {} con dimensión inválida '{}'; se omite",spec.id(),spec.dimension());}continue;}
   var level=server.getLevel(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION,location));
   wanted.add(spec.id());if(category==null||level==null)continue;
   var block=BlockPos.containing(spec.x(),spec.y(),spec.z());if(!level.getChunkSource().hasChunk(block.getX()>>4,block.getZ()>>4))continue;
   var display=displays.get(spec.id());boolean fresh=display==null||display.isRemoved()||display.level()!=level;
   if(!fresh&&!refresh)continue;
   if(fresh){if(display!=null)display.discard();display=new ZoneHolograms.Label(level);display.setInvulnerable(true);display.setNoGravity(true);displays.put(spec.id(),display);}
   var tag=new CompoundTag();tag.putString("text",text(category,rows.apply(category,true),store.season()));tag.putString("billboard","center");tag.putInt("line_width",220);tag.putString("alignment","center");tag.putFloat("view_range",1);var brightness=new CompoundTag();brightness.putInt("block",15);brightness.putInt("sky",15);tag.put("brightness",brightness);tag.putBoolean("shadow",true);tag.putBoolean("see_through",false);
   display.text(tag);display.moveTo(spec.x(),spec.y(),spec.z(),0,0);display.getPersistentData().putBoolean(TAG,true);
   if(fresh&&!level.addFreshEntity(display)){displays.remove(spec.id());display.discard();}
  }
  displays.entrySet().removeIf(e->{if(wanted.contains(e.getKey()))return false;e.getValue().discard();return true;});
 }
}
