package com.ianblk.zianmobs.core;

import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WriteBehindTest {
  @Test void manyMarksCostOneWriteAndCleanStateWritesNothing() {
    var writes = new int[1];
    var batch = new WriteBehind(() -> writes[0]++, e -> fail(), () -> {});
    for (int i = 0; i < 100; i++) batch.mark();
    assertEquals(0, writes[0]);
    assertTrue(batch.flushIfDirty());
    assertTrue(batch.flushIfDirty());
    assertEquals(1, writes[0]);
    assertFalse(batch.dirty());
  }

  @Test void aFailedWriteStaysDirtyWarnsAndRetriesUntilItWorks() {
    var failing = new boolean[] {true};
    var writes = new int[1];
    var failures = new ArrayList<Exception>();
    var recovered = new int[1];
    var batch = new WriteBehind(() -> { if (failing[0]) throw new java.io.IOException("disk"); writes[0]++; }, failures::add, () -> recovered[0]++);
    batch.mark();
    assertFalse(batch.flushIfDirty());
    assertFalse(batch.flushIfDirty());
    assertEquals(2, failures.size());
    assertTrue(batch.dirty());
    failing[0] = false;
    assertTrue(batch.flushIfDirty());
    assertEquals(1, writes[0]);
    assertEquals(1, recovered[0]);
    assertFalse(batch.dirty());
  }
}
