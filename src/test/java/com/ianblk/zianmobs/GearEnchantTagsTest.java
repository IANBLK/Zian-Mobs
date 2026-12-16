package com.ianblk.zianmobs;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
/** Without its vanilla tag a weapon cannot be enchanted at the table or the anvil. */
class GearEnchantTagsTest{
 private static Set<String> values(String path)throws Exception{try(var in=new InputStreamReader(Objects.requireNonNull(GearEnchantTagsTest.class.getResourceAsStream(path),path),StandardCharsets.UTF_8)){var out=new HashSet<String>();JsonParser.parseReader(in).getAsJsonObject().getAsJsonArray("values").forEach(v->out.add(v.getAsString()));return out;}}
 @Test void everyWeaponIsInItsEnchantableTag()throws Exception{
  var tags=Map.of("SWORD","/data/minecraft/tags/item/swords.json","SPEAR","/data/minecraft/tags/item/swords.json","AXE","/data/minecraft/tags/item/axes.json","PICKAXE","/data/minecraft/tags/item/pickaxes.json","BOW","/data/minecraft/tags/item/enchantable/bow.json","CROSSBOW","/data/minecraft/tags/item/enchantable/crossbow.json");
  var missing=new ArrayList<String>();
  try(var in=new InputStreamReader(Objects.requireNonNull(GearEnchantTagsTest.class.getResourceAsStream("/assets/zianmobs/gear-catalog.json")),StandardCharsets.UTF_8)){for(var e:JsonParser.parseReader(in).getAsJsonArray()){var o=e.getAsJsonObject();var path=tags.get(o.get("kind").getAsString());if(path!=null&&!values(path).contains("zianmobs:"+o.get("id").getAsString()))missing.add(o.get("id").getAsString());}}
  assertEquals(List.of(),missing);
 }
}
