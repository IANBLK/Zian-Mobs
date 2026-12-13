package com.ianblk.zianmobs;
import com.ianblk.zianmobs.core.Definitions.*;
import java.util.*;

/** Default mob templates and rare drops for the Blockbench-model mobs. Seeded once per world; admins edit them afterwards. */
final class ModelMobDefaults {
 private ModelMobDefaults(){}
 static final int RARE_PERCENT=3;
 private static LootEntry drop(String item){return new LootEntry("{id:\"zianmobs:"+item+"\",count:1}",RARE_PERCENT,1,1);}
 static Map<String,MobSpec> mobs(){
  var mobs=new LinkedHashMap<String,MobSpec>();
  mobs.put("succubus",new MobSpec("succubus","Succubus","zianmobs:succubus",40,6,0,0,.2,List.of(),Map.of(),"succubus_loot",false));
  mobs.put("dead_traveler_skeleton",new MobSpec("dead_traveler_skeleton","Dead Traveler Skeleton","zianmobs:dead_traveler_skeleton",45,7,4,0,.2,List.of(),Map.of(),"dead_traveler_loot",false));
  return mobs;
 }
 static Map<String,LootSpec> loot(){
  var loot=new LinkedHashMap<String,LootSpec>();
  loot.put("succubus_loot",new LootSpec("succubus_loot","MOB",1,List.of(drop("dawn_blade"),drop("nightfall_bow"),drop("anglerfish_helmet"),drop("anglerfish_chestplate"),drop("anglerfish_leggings"),drop("anglerfish_boots")),"",true));
  loot.put("dead_traveler_loot",new LootSpec("dead_traveler_loot","MOB",1,List.of(drop("duskfang_sword"),drop("grimhew_axe"),drop("gravedigger_pickaxe"),drop("voidpiercer_spear"),drop("dreadbolt_crossbow")),"",true));
  return loot;
 }
}
