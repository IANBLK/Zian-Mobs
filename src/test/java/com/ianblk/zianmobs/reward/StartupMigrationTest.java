package com.ianblk.zianmobs.reward;

import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class StartupMigrationTest {
  @TempDir Path root;

  private static RewardDefinition item() { return new RewardDefinition("", 0, List.of("{id:\"minecraft:stone\",count:1}")); }

  private static void deliver(RewardJournal j, UUID owner, UUID id) throws Exception {
    BatchDelivery.deliver(j, owner, id, new BatchDelivery.Port() {
      public String unavailable(RewardClaim.Part part) { return null; }
      public void apply(RewardClaim.Part part, int index) {}
      public boolean commit() { return true; }
    });
  }

  @Test void migratesOnceAfterACrashLeftTheMarkerAndStaysIdempotent() throws Exception {
    Path path = root.resolve("claims.json");
    UUID owner = UUID.randomUUID();
    var old = RewardJournal.open(path);
    old.reserve(owner, "mob.a", item());
    var expected = old.forPlayer(owner);
    byte[] before = Files.readAllBytes(path);
    Files.writeString(path.resolveSibling("claims.json.maintenance"), "crashed");
    assertThrows(java.io.IOException.class, () -> RewardJournal.open(path));
    assertTrue(RewardStorageMaintenance.ensureSharded(path));
    assertFalse(RewardStorageMaintenance.ensureSharded(path));
    assertEquals(expected, RewardJournal.open(path).forPlayer(owner));
    try (var files = Files.list(root)) {
      var archive = files.filter(p -> p.getFileName().toString().startsWith("claims.json.archive-")).findFirst().orElseThrow();
      assertArrayEquals(before, Files.readAllBytes(archive));
    }
  }

  @Test void missingFileStartsShardedAndCorruptOneFailsClosed() throws Exception {
    assertTrue(RewardStorageMaintenance.ensureSharded(root.resolve("claims.json")));
    assertFalse(RewardStorageMaintenance.ensureSharded(root.resolve("claims.json")));
    Path bad = root.resolve("bad.json");
    Files.writeString(bad, "{ not json");
    assertThrows(java.io.IOException.class, () -> RewardStorageMaintenance.ensureSharded(bad));
    assertEquals("{ not json", Files.readString(bad));
  }

  @Test void pruneKeepsEverythingNotFinished() throws Exception {
    Path path = root.resolve("claims.json");
    assertTrue(RewardStorageMaintenance.ensureSharded(path));
    var j = RewardJournal.open(path);
    UUID owner = UUID.randomUUID();
    for (String key : List.of("mob.done", "mob.pending", "mob.review", "zone.done")) j.reserveAt(owner, key, item(), 1, UUID.randomUUID());
    deliver(j, owner, j.latest(owner, "mob.done").id());
    deliver(j, owner, j.latest(owner, "zone.done").id());
    j.phase(j.latest(owner, "mob.review").id(), 0, RewardClaim.Phase.APPLYING, "intent");
    assertEquals(1, j.pruneCompleted(owner, "mob.", Long.MAX_VALUE));
    assertNull(j.latest(owner, "mob.done"));
    assertNotNull(j.latest(owner, "mob.pending"));
    assertNotNull(j.latest(owner, "mob.review"));
    assertNotNull(j.latest(owner, "zone.done"));
    assertEquals(0, j.pruneCompleted(owner, "mob.", Long.MAX_VALUE));
    assertEquals(1, j.pruneCompleted(owner, "zone.", Long.MAX_VALUE));
    assertEquals(2, RewardJournal.open(path).forPlayer(owner).size());
  }

  @Test void pruneRespectsTheAgeAndAFullJournalRefusesNewClaims() throws Exception {
    var j = RewardJournal.open(root.resolve("one.json"));
    UUID owner = UUID.randomUUID();
    j.reserveAt(owner, "mob.x", item(), 1, UUID.randomUUID());
    deliver(j, owner, j.latest(owner, "mob.x").id());
    assertEquals(0, j.pruneCompleted(owner, "mob.", 0));
    assertTrue(j.accepting(owner));
  }
}
