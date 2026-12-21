package com.ianblk.zianmobs.storage;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.util.Properties;
import static org.junit.jupiter.api.Assertions.*;

class StorageRetentionTest {
    @Test void retentionKeepsOtherSettingsAndLeavesNoTemporaryFile(@TempDir Path dir) throws Exception {
        Files.writeString(dir.resolve("storage.properties"), "mobs=sqlite-v1\nutilities.history-days=5\n");
        StorageRetention.save(dir, 90, 30);
        var p = new Properties();
        try (var r = Files.newBufferedReader(dir.resolve("storage.properties"))) { p.load(r); }
        assertEquals("sqlite-v1", p.getProperty("mobs"));
        assertEquals("5", p.getProperty("utilities.history-days"));
        assertEquals("90", p.getProperty("mobs.history-days"));
        assertEquals("30", p.getProperty("mobs.inactive-days"));
        try (var files = Files.list(dir)) { assertEquals(1, files.count()); }
    }
    @Test void retentionFailsClosedWithoutSqliteConfig(@TempDir Path dir) {
        assertThrows(java.io.IOException.class, () -> StorageRetention.save(dir, 90, 30));
        assertFalse(Files.exists(dir.resolve("storage.properties")));
    }
}
