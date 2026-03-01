package com.example.inferenceframework.slidingwindow;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

public class InMemorySlidingWindowStoreTest {
    @Test
    void keepsWindowSize() {
        InMemorySlidingWindowStore store = new InMemorySlidingWindowStore(2, null);
        store.addEvent("user", Map.of("event_id", "1"));
        store.addEvent("user", Map.of("event_id", "2"));
        store.addEvent("user", Map.of("event_id", "3"));

        List<Map<String, Object>> window = store.getWindow("user");
        assertEquals(2, window.size());
        assertEquals("2", window.get(0).get("event_id"));
        assertEquals("3", window.get(1).get("event_id"));
    }
}
