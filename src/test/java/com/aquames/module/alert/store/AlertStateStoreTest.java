package com.aquames.module.alert.store;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 预警个人状态存储单元测试：持久化、重新加载、忽略与恢复。
 */
class AlertStateStoreTest {

    @TempDir
    Path tempDir;

    @Test
    void ackIgnoreRestoreAndReload() throws Exception {
        Path file = tempDir.resolve("data").resolve("alert-state.json");
        AlertStateStore store = new AlertStateStore(file.toString());
        store.load();
        assertNull(store.get(1L, "STOCK_LOW:1"));

        store.ack(1L, "STOCK_LOW:1");
        AlertStateStore.Entry ack = store.get(1L, "STOCK_LOW:1");
        assertNotNull(ack);
        assertEquals(AlertStateStore.STATUS_ACK, ack.getStatus());
        assertNull(store.get(2L, "STOCK_LOW:1"));
        assertTrue(Files.exists(file));

        AlertStateStore reloaded = new AlertStateStore(file.toString());
        reloaded.load();
        assertEquals(AlertStateStore.STATUS_ACK, reloaded.get(1L, "STOCK_LOW:1").getStatus());

        reloaded.ignore(1L, "STOCK_LOW:1", 24);
        AlertStateStore.Entry ignored = reloaded.get(1L, "STOCK_LOW:1");
        assertNotNull(ignored);
        assertEquals(AlertStateStore.STATUS_IGNORED, ignored.getStatus());
        assertNotNull(ignored.getIgnoreUntil());
        assertTrue(ignored.getIgnoreUntil() > System.currentTimeMillis());

        reloaded.restore(1L, "STOCK_LOW:1");
        assertNull(reloaded.get(1L, "STOCK_LOW:1"));
    }

    @Test
    void corruptStateFileFallsBackToMemory() throws Exception {
        Path file = tempDir.resolve("alert-state.json");
        Files.write(file, "{not-json".getBytes("UTF-8"));
        AlertStateStore store = new AlertStateStore(file.toString());
        store.load();
        assertNull(store.get(1L, "ANY"));
        store.ack(1L, "ANY");
        assertEquals(AlertStateStore.STATUS_ACK, store.get(1L, "ANY").getStatus());
    }
}
