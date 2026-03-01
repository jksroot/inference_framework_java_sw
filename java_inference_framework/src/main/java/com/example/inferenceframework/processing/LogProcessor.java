package com.example.inferenceframework.processing;

import com.example.inferenceframework.features.FeatureStore;
import com.example.inferenceframework.models.ModelInterface;
import com.example.inferenceframework.output.OutputEvent;
import com.example.inferenceframework.slidingwindow.SlidingWindowStore;
import java.util.List;
import java.util.Map;

public class LogProcessor {
    private final FeatureStore featureStore;
    private final ModelInterface model;
    private final SlidingWindowStore slidingWindowStore;

    public LogProcessor(FeatureStore featureStore, ModelInterface model, SlidingWindowStore slidingWindowStore) {
        this.featureStore = featureStore;
        this.model = model;
        this.slidingWindowStore = slidingWindowStore;
    }

    public List<OutputEvent> processBatch(List<Map<String, Object>> validatedBatch) {
        if (validatedBatch == null || validatedBatch.isEmpty()) {
            return List.of();
        }
        List<String> userIds = validatedBatch.stream()
            .map(record -> record.get("user_id"))
            .filter(value -> value != null)
            .map(Object::toString)
            .distinct()
            .toList();

        Map<String, Map<String, Object>> features = featureStore.getFeaturesForUsers(userIds);

        List<Map<String, Object>> windowBatch = List.of();
        if (slidingWindowStore != null) {
            windowBatch = slidingWindowStore.getWindowBatch(userIds);
        }

        List<OutputEvent> events = model.process(validatedBatch, features, windowBatch);

        if (slidingWindowStore != null) {
            for (Map<String, Object> record : validatedBatch) {
                Object userId = record.get("user_id");
                if (userId != null) {
                    slidingWindowStore.addEvent(userId.toString(), record);
                }
            }
        }

        return events;
    }
}
