package com.ianblk.zianmobs.reward;

import java.nio.file.Path;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class ParticipantRewardTest {
  @TempDir Path dir;

  @Test void everyParticipantGetsAClaimAndTheOfflineOneWaitsPending() throws Exception {
    var journal = RewardJournal.open(dir.resolve("claims.json"));
    var online = UUID.randomUUID();
    var offline = UUID.randomUUID();
    String key = "zone." + UUID.randomUUID();
    var reward = new RewardDefinition("", 0, List.of("{id:\"minecraft:stone\",count:1}"));
    for (UUID player : List.of(online, offline)) assertTrue(journal.reserveAt(player, key, reward, 1, UUID.nameUUIDFromBytes(key.getBytes())));
    var applied = new ArrayList<UUID>();
    for (UUID player : List.of(online, offline))
      BatchDelivery.deliver(journal, player, journal.latest(player, key).id(), new BatchDelivery.Port() {
        public String unavailable(RewardClaim.Part part) { return player.equals(offline) ? "player_unavailable" : null; }
        public void apply(RewardClaim.Part part, int index) { applied.add(player); }
        public boolean commit() { return true; }
      });
    assertEquals(List.of(online), applied);
    assertTrue(journal.latest(online, key).complete());
    assertFalse(journal.latest(offline, key).complete());
    assertFalse(journal.latest(offline, key).review());
    BatchDelivery.deliver(journal, offline, journal.latest(offline, key).id(), new BatchDelivery.Port() {
      public String unavailable(RewardClaim.Part part) { return null; }
      public void apply(RewardClaim.Part part, int index) { applied.add(offline); }
      public boolean commit() { return true; }
    });
    assertTrue(journal.latest(offline, key).complete());
    assertFalse(journal.reserveAt(offline, key, reward, 2, UUID.nameUUIDFromBytes(key.getBytes())));
  }
}
