package com.example.inferenceframework.processing;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.example.inferenceframework.config.ModelConfig;
import com.example.inferenceframework.features.FeatureStore;
import com.example.inferenceframework.models.LoginAnomalyModel;
import com.example.inferenceframework.output.OutputEvent;
import com.example.inferenceframework.slidingwindow.InMemorySlidingWindowStore;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

public class LogProcessorTest {
    @Test
    void processesBatchAndUpdatesWindow() throws Exception {
        FeatureStore featureStore = new FeatureStore("features/user_features.json");
        ModelConfig modelConfig = new ModelConfig();
        LoginAnomalyModel model = new LoginAnomalyModel(modelConfig);
        InMemorySlidingWindowStore store = new InMemorySlidingWindowStore(10, null);
        LogProcessor processor = new LogProcessor(featureStore, model, store);

        List<Map<String, Object>> batch = List.of(
            Map.of("user_id", "abc", "log_type", "login"),
            Map.of("user_id", "abc", "log_type", "login")
        );

        List<OutputEvent> events = processor.processBatch(batch);
        assertEquals(2, events.size());
        assertEquals(2, store.getWindow("abc").size());
    }
}
