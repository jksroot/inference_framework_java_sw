package com.example.inferenceframework.output;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.Map;
import org.junit.jupiter.api.Test;

public class OutputEventTest {
    @Test
    void createsOutputEvent() {
        OutputEvent event = OutputEvent.create("abc", 0.42, Map.of("detail", "value"), "model");
        assertNotNull(event.getEventId());
        assertEquals("abc", event.getUserId());
        assertEquals("model", event.getModelId());
    }
}
