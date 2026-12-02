package com.ianblk.zianmobs.core;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
class HumanReferencesTest {
 @TempDir Path temp;
 @Test void stableOwnerBoundAliasesSurviveRestartAndLegacyUuidsRemainValid()throws Exception{
  var path=temp.resolve("refs.json");var refs=new HumanReferences(path,"GTS");var owner=UUID.randomUUID();var id=UUID.randomUUID();
  String code=refs.reference(id,owner,"IANBLK");assertEquals("GTS-IANBLK-0001",code);assertEquals(id,new HumanReferences(path,"GTS").resolve(code,owner));assertEquals(code,refs.reference(id,owner,"NEWNAME"));assertEquals(id,refs.resolve(id.toString(),owner));assertThrows(IllegalArgumentException.class,()->refs.resolve(code,UUID.randomUUID()));assertThrows(IllegalArgumentException.class,()->refs.reference(id,UUID.randomUUID(),"IANBLK"));assertNotEquals(code,refs.reference(UUID.randomUUID(),owner,"IANBLK"));
 }
 @Test void unreadableIndexIsNotOverwritten()throws Exception{var path=temp.resolve("refs.json");java.nio.file.Files.writeString(path,"{}");assertThrows(java.io.IOException.class,()->new HumanReferences(path,"GTS"));assertEquals("{}",java.nio.file.Files.readString(path));}
 @Test void referencesStayBoundedKeepTheNewestAndNeverReuseASequence()throws Exception{
  var path=temp.resolve("cap.json");var refs=new HumanReferences(path,"MOBS");var owner=UUID.randomUUID();var first=UUID.randomUUID();UUID last=null;
  refs.reference(first,owner,"IAN");for(int i=0;i<HumanReferences.LIMIT+50;i++){last=UUID.randomUUID();refs.reference(last,owner,"IAN");}
  assertNull(refs.entry(first));assertNotNull(refs.entry(last));
  assertEquals(refs.entry(last).reference(),new HumanReferences(path,"MOBS").entry(last).reference());
  assertTrue(refs.reference(UUID.randomUUID(),owner,"IAN").endsWith(String.format("-%04d",HumanReferences.LIMIT+52)));
 }
 @Test void syntaxErrorIsAnInvalidFileNotAnUncheckedCrash()throws Exception{var path=temp.resolve("bad.json");java.nio.file.Files.writeString(path,"{ not json");assertThrows(java.io.IOException.class,()->new HumanReferences(path,"MOBS"));assertEquals("{ not json",java.nio.file.Files.readString(path));}
}
