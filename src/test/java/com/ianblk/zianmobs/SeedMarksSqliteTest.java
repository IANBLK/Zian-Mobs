package com.ianblk.zianmobs;
import com.ianblk.zianmobs.core.*;
import com.ianblk.zianmobs.storage.*;
import java.nio.file.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
/** The seed marker must be read through StorageFiles: with SQLite storage it no longer exists as a plain file. */
class SeedMarksSqliteTest {
 @TempDir Path world;
 @AfterEach void close()throws Exception{StorageFiles.closeAll();}
 @Test void seedMarksAreReadFromSqliteStorage()throws Exception{
  Path marker=world.resolve("data/zianmobs/model-mobs-seeded.json");AtomicJson.write(marker,java.util.List.of("v1","v2"));
  StorageMaintenance.migrateOffline(world);
  assertTrue(Files.isRegularFile(world.resolve("zian-storage/mobs.db")));
  assertTrue(StorageFiles.exists(marker));
  assertEquals(java.util.List.of("v1","v2"),ModelMobDefaults.readMarks(marker));
 }
}
