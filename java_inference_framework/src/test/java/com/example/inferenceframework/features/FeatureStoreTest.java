package com.example.inferenceframework.features;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

public class FeatureStoreTest {
    @Test
    void loadsFeaturesForUsers() throws Exception {
        FeatureStore store = new FeatureStore("features/user_features.json");
        Map<String, Map<String, Object>> features = store.getFeaturesForUsers(List.of("abc", "missing"));

        assertEquals(1, features.size());
        assertTrue(features.containsKey("abc"));
    }
}
