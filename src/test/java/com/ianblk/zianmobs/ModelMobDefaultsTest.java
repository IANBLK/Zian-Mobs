package com.ianblk.zianmobs;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class ModelMobDefaultsTest{
 @Test void defaultsFormAValidConfigWithoutDrops(){
  var config=new Zones.Config(7,ModelMobDefaults.mobs(),Map.of(),Map.of());
  assertEquals(Set.of("succubus","dead_traveler_skeleton"),config.mobs().keySet());
  config.mobs().values().forEach(m->assertEquals("",m.loot()));
 }
 private static Zones.Config empty(){return new Zones.Config(7,Map.of(),Map.of(),Map.of());}
 @Test void seedsOnceAndNeverOverwritesAdminEntries(){
  var admin=new com.ianblk.zianmobs.core.Definitions.MobSpec("succubus","Mía","zianmobs:succubus",99,1,0,0,0,List.of(),Map.of(),"",false);
  var config=new Zones.Config(7,Map.of("succubus",admin),Map.of(),Map.of());
  var seeded=ModelMobDefaults.seedIfNeeded(config,false);
  assertNotSame(config,seeded);
  assertSame(admin,seeded.mobs().get("succubus"));
  assertTrue(seeded.mobs().containsKey("dead_traveler_skeleton"));assertTrue(seeded.loot().isEmpty());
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

 private static com.ianblk.zianmobs.core.Definitions.MobSpec plain(String id){return new com.ianblk.zianmobs.core.Definitions.MobSpec(id,id,"minecraft:zombie",20,1,0,0,0,List.of(),Map.of(),"",false);}
 @Test void bossSeedingOnAWorldSeededWithV1AddsOnlyTheThreeBossesWithoutOverwriting(){
  var admin=new com.ianblk.zianmobs.core.Definitions.MobSpec("morghul","Mío","zianmobs:morghul",99,1,0,0,0,List.of(),Map.of(),"",false);
  var mobs=new HashMap<>(ModelMobDefaults.mobs());mobs.put("morghul",admin);mobs.put("other",plain("other"));
  var config=new Zones.Config(7,mobs,Map.of(),Map.of());
  var seeded=ModelMobDefaults.seedBossesIfNeeded(config,false);
  assertNotSame(config,seeded);
  assertEquals(Set.of("succubus","dead_traveler_skeleton","other","morghul","frostmaw","zelvadia"),seeded.mobs().keySet());
  assertSame(admin,seeded.mobs().get("morghul"));assertSame(mobs.get("other"),seeded.mobs().get("other"));
  assertTrue(seeded.mobs().get("frostmaw").boss()&&seeded.mobs().get("zelvadia").boss());
  seeded.mobs().values().stream().filter(m->!m.id().equals("other")).forEach(m->assertEquals("",m.loot()));
 }
 @Test void bossSeedingDoesNotRepeatOnceTheMarkerHasV2(){
  var config=new Zones.Config(7,ModelMobDefaults.mobs(),Map.of(),Map.of());
  assertSame(config,ModelMobDefaults.seedBossesIfNeeded(config,true));
  assertEquals(Set.of("succubus","dead_traveler_skeleton"),config.mobs().keySet());
 }
 @Test void bossSeedingRespectsTheLimitCountingOnlyIdsReallyAdded(){
  var mobs=new HashMap<String,com.ianblk.zianmobs.core.Definitions.MobSpec>();
  for(int i=0;i<254;i++)mobs.put("m"+i,plain("m"+i));
  var full=new Zones.Config(7,mobs,Map.of(),Map.of());
  assertSame(full,ModelMobDefaults.seedBossesIfNeeded(full,false));
  mobs.remove("m0");
  var room=new Zones.Config(7,mobs,Map.of(),Map.of());
  assertEquals(256,ModelMobDefaults.seedBossesIfNeeded(room,false).mobs().size());
  mobs.put("m0",plain("m0"));mobs.put("morghul",plain("morghul"));mobs.remove("m1");
  assertEquals(256,ModelMobDefaults.seedBossesIfNeeded(new Zones.Config(7,mobs,Map.of(),Map.of()),false).mobs().size());
 }
 @Test void bossesAreValidMobsWithTheRegisteredEntities(){
  assertEquals(Set.of("morghul","frostmaw","zelvadia"),ModelMobDefaults.bosses().keySet());
  ModelMobDefaults.bosses().forEach((id,m)->{assertEquals("zianmobs:"+id,m.entity());assertTrue(m.boss());});
 }
 @Test void bossAttackDefaultsMatchTheirImpactTicksAndLeaveOtherIdsAlone(){
  assertEquals(26,Tuning.attack("morghul").windup());assertEquals(21,Tuning.attack("frostmaw").windup());assertEquals(11,Tuning.attack("zelvadia").windup());
  assertEquals(5,Tuning.attack("dead_traveler_skeleton").windup());assertEquals(50,Tuning.attack("oni_brute").cooldown());
 }
 @Test void damagedSeedMarkersAreRejectedAndNullsFiltered(){
  assertEquals(List.of("v1","v2"),ModelMobDefaults.parseMarks("[\"v1\",\"v2\"]"));
  assertEquals(List.of("v1"),ModelMobDefaults.parseMarks("[\"v1\",null]"));
  for(var bad:List.of("","   ","null","{\"a\":1}","[\"v1\"","[1]","[[\"v1\"]]","nope"))assertThrows(IllegalArgumentException.class,()->ModelMobDefaults.parseMarks(bad),bad);
 }
 @Test void bossWindupMustStayBelowTheAnimationLength(){
  Tuning.requireWindup("morghul",59);Tuning.requireWindup("zelvadia",18);Tuning.requireWindup("oni_brute",100);
  assertThrows(IllegalArgumentException.class,()->Tuning.requireWindup("morghul",60));
  assertThrows(IllegalArgumentException.class,()->Tuning.requireWindup("zelvadia",19));
  Tuning.BOSS.forEach((id,a)->assertTrue(a.windup()<=Tuning.BOSS_WINDUP_MAX.get(id)));
 }
}
