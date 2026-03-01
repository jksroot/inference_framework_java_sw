package com.example.inferenceframework.slidingwindow;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

public class FileSlidingWindowStoreTest {
    @Test
    void storesEventsOnDisk() throws Exception {
        Path tempDir = Files.createTempDirectory("window-store");
        FileSlidingWindowStore store = new FileSlidingWindowStore(tempDir, 2, null);

        store.addEvent("user", Map.of("event_id", "1"));
        store.addEvent("user", Map.of("event_id", "2"));

        List<Map<String, Object>> window = store.getWindow("user");
        assertEquals(2, window.size());
    }
}
