package com.ianblk.zianmobs;
import com.ianblk.zianmobs.core.Definitions.*;
import java.util.*;

/** Default mob templates (no drops; admins assign them) for the Blockbench-model mobs. Seeded once per world; admins edit them afterwards. */
final class ModelMobDefaults {
 private ModelMobDefaults(){}
 static final int LIMIT=256;
 static boolean fits(Zones.Config config){return config.mobs().size()+2<=LIMIT;}
 /** Returns the same instance when nothing is seeded (already seeded, or no room); existing ids are never overwritten. */
 static Zones.Config seedIfNeeded(Zones.Config config,boolean alreadySeeded){
  if(alreadySeeded||!fits(config))return config;
  var seededMobs=new LinkedHashMap<>(config.mobs());
  mobs().forEach(seededMobs::putIfAbsent);
  return new Zones.Config(config.schema(),seededMobs,config.loot(),config.zones());
 }
 static Map<String,MobSpec> mobs(){
  var mobs=new LinkedHashMap<String,MobSpec>();
  mobs.put("succubus",new MobSpec("succubus","Súcubo","zianmobs:succubus",40,6,0,0,.2,List.of(),Map.of(),"",false));
  mobs.put("dead_traveler_skeleton",new MobSpec("dead_traveler_skeleton","Esqueleto del Viajero Muerto","zianmobs:dead_traveler_skeleton",45,7,4,0,.2,List.of(),Map.of(),"",false));
  return mobs;
 }
}
