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
}
