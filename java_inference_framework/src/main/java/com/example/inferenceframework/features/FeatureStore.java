package com.example.inferenceframework.features;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FeatureStore {
    private final Map<String, Map<String, Object>> features;

    public FeatureStore(String resourcePath) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
            if (is == null) {
                this.features = new HashMap<>();
                return;
            }
            Map<String, Map<String, Object>> loaded = mapper.readValue(
                is,
                new TypeReference<>() {}
            );
            this.features = loaded == null ? new HashMap<>() : loaded;
        }
    }

    public Map<String, Map<String, Object>> getFeaturesForUsers(List<String> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<String, Map<String, Object>> result = new HashMap<>();
        for (String userId : userIds) {
            Map<String, Object> userFeatures = features.get(userId);
            if (userFeatures != null) {
                result.put(userId, userFeatures);
            }
        }
        return result;
    }
}
