package com.ianblk.zianmobs.stats;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class StatsStoreTest {
  @TempDir Path dir;
  private final List<String> warnings = new ArrayList<>();
  private StatsStore open() { return new StatsStore(dir.resolve("stats.json"), warnings::add); }
  private static final UUID A = new UUID(0, 1), B = new UUID(0, 2), C = new UUID(0, 3);

  @Test void addsToTotalAndSeasonAndSurvivesReload() {
    var s = open();
    s.kill(A, "Ana", false); s.kill(A, "Ana", true); s.add(A, "Ana", 0, 0, 1, 90, 12.5, 3);
    s.flush();
    var r = open();
    assertEquals(1, r.total(A).mobKills); assertEquals(1, r.total(A).bossKills);
    assertEquals(1, r.season(A).deaths); assertEquals(90, r.season(A).dungeonSeconds);
    assertEquals(12.5, r.total(A).damageDealt, 1e-9); assertEquals("Ana", r.name(A));
  }

  @Test void hologramNamesAreValidatedAndUnique() {
    assertEquals("kills-1", StatsStore.uniqueName("kills", List.of()));
    assertEquals("kills-3", StatsStore.uniqueName("kills", List.of("kills-1", "kills-2", "ab12cd34")));
    assertTrue(StatsStore.validName("top_1-a")); assertTrue(StatsStore.validName("a".repeat(24)));
    assertFalse(StatsStore.validName("a".repeat(25))); assertFalse(StatsStore.validName("")); assertFalse(StatsStore.validName("Ab"));
    assertFalse(StatsStore.validName("a b")); assertFalse(StatsStore.validName(null));
  }

  @Test void rankingOrdersByValueThenNameAndSkipsZeros() {
    var s = open();
    s.add(A, "zoe", 5, 0, 0, 0, 0, 0); s.add(B, "Ana", 5, 0, 0, 0, 0, 0); s.add(C, "Bea", 9, 0, 0, 0, 0, 0);
    s.add(new UUID(0, 4), "Cero", 0, 0, 1, 0, 0, 0);
    var rows = s.sorted(Category.KILLS, false);
    assertEquals(List.of(C, B, A), rows.stream().map(StatsStore.Row::id).toList());
    assertEquals(9, rows.getFirst().value());
    assertEquals(1, s.sorted(Category.DEATHS, true).size());
  }

  @Test void seasonResetKeepsTotalsAndArchivesTheSeason() throws Exception {
    var s = open();
    s.kill(A, "Ana", false); s.kill(A, "Ana", false);
    assertEquals(1, s.resetSeason(dir));
    assertEquals(2, s.season());
    assertEquals(0, s.season(A).mobKills); assertEquals(2, s.total(A).mobKills);
    assertTrue(Files.exists(dir.resolve("stats-season-1.json")));
    assertTrue(Files.readString(dir.resolve("stats-season-1.json")).contains("\"mobKills\": 2"));
    s.kill(A, "Ana", false); s.flush();
    assertEquals(1, open().season(A).mobKills);
    assertEquals(3, open().total(A).mobKills);
  }

  @Test void seasonResetFailsClosedWhenTheCopyAlreadyExists() throws Exception {
    var s = open();
    s.kill(A, "Ana", false);
    Files.writeString(dir.resolve("stats-season-1.json"), "{}");
    assertThrows(java.io.IOException.class, () -> s.resetSeason(dir));
    assertEquals(1, s.season()); assertEquals(1, s.season(A).mobKills);
  }

  @Test void corruptFileIsSetAsideAndStartsEmpty() throws Exception {
    Files.writeString(dir.resolve("stats.json"), "{ esto no es json");
    var s = open();
    assertEquals(0, s.sorted(Category.KILLS, false).size());
    try (var files = Files.list(dir)) { assertTrue(files.anyMatch(p -> p.getFileName().toString().startsWith("stats-corrupt-"))); }
    assertFalse(warnings.isEmpty());
    s.kill(A, "Ana", false); s.flush();
    assertEquals(1, open().total(A).mobKills);
  }

  @Test void futureVersionIsNeverOverwritten() throws Exception {
    var text = "{\"formatVersion\":99,\"season\":4,\"total\":{},\"current\":{},\"names\":{},\"holograms\":[]}";
    Files.writeString(dir.resolve("stats.json"), text);
    var s = open();
    assertTrue(s.readOnly());
    s.kill(A, "Ana", false); s.flush();
    assertEquals(text, Files.readString(dir.resolve("stats.json")));
    assertThrows(IllegalStateException.class, () -> s.resetSeason(dir));
  }

  @Test void hologramsPersistAndFindByNameIgnoresCase() {
    var s = open();
    s.add(A, "Ana", 1, 0, 0, 0, 0, 0);
    s.addHologram(new StatsStore.Hologram("h1", "minecraft:overworld", 1, 2, 3, "kills"));
    var r = open();
    assertEquals(1, r.holograms().size()); assertEquals(A, r.find("ANA"));
    assertTrue(r.removeHologram("h1")); assertEquals(0, open().holograms().size());
  }

  @Test void movedAndRecategorizedHologramIsSavedWithoutDuplicates() {
    var s = open();
    s.addHologram(new StatsStore.Hologram("h1", "minecraft:overworld", 1, 2, 3, "kills"));
    assertTrue(s.updateHologram("h1", h -> new StatsStore.Hologram(h.id(), h.dimension(), h.x() + 0.5, h.y() + 0.5, h.z(), "jefes")));
    assertFalse(s.updateHologram("nope", h -> h));
    var r = open().holograms();
    assertEquals(1, r.size()); assertEquals(1.5, r.get(0).x()); assertEquals(2.5, r.get(0).y()); assertEquals("jefes", r.get(0).category());
  }

  @Test void formatsNumbersAndTime() {
    assertEquals("1.234.567", StatsFormat.number(1234567, '.'));
    assertEquals("999", StatsFormat.number(999, ','));
    assertEquals("1,000", StatsFormat.number(1000, ','));
    assertEquals("2 h 5 min", StatsFormat.time(7500, '.'));
    assertEquals("5 min", StatsFormat.time(300, '.'));
    assertEquals("40 s", StatsFormat.time(40, '.'));
    assertEquals("1.200 h 0 min", StatsFormat.time(1200 * 3600L, '.'));
    assertEquals("0", StatsFormat.value(Category.DAMAGE, 0, '.'));
  }

  @Test void nonFiniteDamageDoesNotBreakSerialization() {
    var s = open();
    s.add(A, "Ana", 1, 0, 0, 0, Double.POSITIVE_INFINITY, Double.NaN);
    assertTrue(s.flush());
    var r = open();
    assertEquals(1, r.total(A).mobKills); assertEquals(0, r.total(A).damageDealt, 1e-9);
  }
}
