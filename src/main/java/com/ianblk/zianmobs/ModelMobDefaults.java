package com.ianblk.zianmobs;
import com.ianblk.zianmobs.core.Definitions.*;
import java.util.*;

/** Default mob templates (no drops; admins assign them) for the Blockbench-model mobs. Seeded once per world; admins edit them afterwards. */
final class ModelMobDefaults {
 private ModelMobDefaults(){}
 static final int LIMIT=256;
 static boolean fits(Zones.Config config){return fits(config,mobs());}
 /** Counts only the ids that would really be added. */
 static boolean fits(Zones.Config config,Map<String,MobSpec> additions){return config.mobs().size()+additions.keySet().stream().filter(id->!config.mobs().containsKey(id)).count()<=LIMIT;}
 /** Returns the same instance when nothing is seeded (already seeded, or no room); existing ids are never overwritten. */
 static Zones.Config seedIfNeeded(Zones.Config config,boolean alreadySeeded){
  if(alreadySeeded||!fits(config))return config;
  var seededMobs=new LinkedHashMap<>(config.mobs());
  mobs().forEach(seededMobs::putIfAbsent);
  return new Zones.Config(config.schema(),seededMobs,config.loot(),config.zones());
 }
 /** Second seeding (marker "v2" in model-mobs-seeded.json): adds only the three Blockbench bosses to worlds that already got v1. Same rules as v1. */
 static Zones.Config seedBossesIfNeeded(Zones.Config config,boolean alreadySeeded){
  if(alreadySeeded||!fits(config,bosses()))return config;
  var seededMobs=new LinkedHashMap<>(config.mobs());
  bosses().forEach(seededMobs::putIfAbsent);
  return new Zones.Config(config.schema(),seededMobs,config.loot(),config.zones());
 }
 /** Reads the seeding marker. Nulls are ignored; anything that is not a JSON array of strings (broken, empty, null) throws so the caller can fall back safely. */
 static List<String> readMarks(java.nio.file.Path path)throws java.io.IOException{return parseMarks(java.nio.file.Files.readString(path));}
 static List<String> parseMarks(String text){
  com.google.gson.JsonElement root;try{root=com.google.gson.JsonParser.parseString(text);}catch(RuntimeException error){throw new IllegalArgumentException("JSON roto");}
  if(!root.isJsonArray())throw new IllegalArgumentException("se esperaba una lista");
  var marks=new ArrayList<String>();
  for(var item:root.getAsJsonArray()){if(item.isJsonNull())continue;if(!item.isJsonPrimitive()||!item.getAsJsonPrimitive().isString())throw new IllegalArgumentException("marca no válida");marks.add(item.getAsString());}
  return marks;
 }
 static Map<String,MobSpec> bosses(){
  var mobs=new LinkedHashMap<String,MobSpec>();
  mobs.put("morghul",new MobSpec("morghul","Morghul, Bestia del Abismo","zianmobs:morghul",600,14,10,0,.9,List.of(),Map.of(),"",true));
  mobs.put("frostmaw",new MobSpec("frostmaw","Frostmaw, Yeti Alfa","zianmobs:frostmaw",400,12,8,0,.8,List.of(),Map.of(),"",true));
  mobs.put("zelvadia",new MobSpec("zelvadia","Zelvadia","zianmobs:zelvadia",450,11,6,0,.8,List.of(),Map.of(),"",true));
  return mobs;
 }
 static Map<String,MobSpec> mobs(){
  var mobs=new LinkedHashMap<String,MobSpec>();
  mobs.put("succubus",new MobSpec("succubus","Súcubo","zianmobs:succubus",40,6,0,0,.2,List.of(),Map.of(),"",false));
  mobs.put("dead_traveler_skeleton",new MobSpec("dead_traveler_skeleton","Esqueleto del Viajero Muerto","zianmobs:dead_traveler_skeleton",45,7,4,0,.2,List.of(),Map.of(),"",false));
  return mobs;
 }
}
