package com.ianblk.zianmobs;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class ModelMobDefaultsTest{
 @Test void defaultsFormAValidConfigWithOnlyRareKnownDrops()throws Exception{
  var config=new Zones.Config(7,ModelMobDefaults.mobs(),ModelMobDefaults.loot(),Map.of());
  assertEquals(Set.of("succubus","dead_traveler_skeleton"),config.mobs().keySet());
  Set<String> known=new HashSet<>(List.of("anglerfish_helmet","anglerfish_chestplate","anglerfish_leggings","anglerfish_boots"));
  try(var in=new InputStreamReader(getClass().getResourceAsStream("/assets/zianmobs/gear-catalog.json"),StandardCharsets.UTF_8)){JsonParser.parseReader(in).getAsJsonArray().forEach(e->known.add(e.getAsJsonObject().get("id").getAsString()));}
  for(var loot:config.loot().values()){assertTrue(loot.independent());for(var entry:loot.entries()){assertTrue(entry.weight()<=10);var id=entry.item().replaceAll(".*zianmobs:([a-z_]+).*","$1");assertTrue(known.contains(id),id);}}
 }
 private static Zones.Config empty(){return new Zones.Config(7,Map.of(),Map.of(),Map.of());}
 @Test void seedsOnceAndNeverOverwritesAdminEntries(){
  var admin=new com.ianblk.zianmobs.core.Definitions.MobSpec("succubus","Mía","zianmobs:succubus",99,1,0,0,0,List.of(),Map.of(),"",false);
  var config=new Zones.Config(7,Map.of("succubus",admin),Map.of(),Map.of());
  var seeded=ModelMobDefaults.seedIfNeeded(config,false);
  assertNotSame(config,seeded);
  assertSame(admin,seeded.mobs().get("succubus"));
  assertTrue(seeded.mobs().containsKey("dead_traveler_skeleton"));assertEquals(2,seeded.loot().size());
  assertEquals("Esqueleto del Viajero Muerto",seeded.mobs().get("dead_traveler_skeleton").name());
 }
 @Test void doesNotSeedAgainWhenMarkerExistsEvenIfAdminDeletedEntries(){
  var config=empty();
  assertSame(config,ModelMobDefaults.seedIfNeeded(config,true));
 }
 @Test void skipsSeedingWhenTheLimitWouldBeExceeded(){
  var mobs=new HashMap<String,com.ianblk.zianmobs.core.Definitions.MobSpec>();
  for(int i=0;i<255;i++){var id="m"+i;mobs.put(id,new com.ianblk.zianmobs.core.Definitions.MobSpec(id,id,"minecraft:zombie",20,1,0,0,0,List.of(),Map.of(),"",false));}
  var full=new Zones.Config(7,mobs,Map.of(),Map.of());
  assertFalse(ModelMobDefaults.fits(full));assertSame(full,ModelMobDefaults.seedIfNeeded(full,false));
 }
}
