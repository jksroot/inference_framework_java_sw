package com.example.inferenceframework.models;

import com.example.inferenceframework.config.ModelConfig;
import com.example.inferenceframework.output.OutputEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class LoginAnomalyModel implements ModelInterface {
    private final double threshold;

    public LoginAnomalyModel(ModelConfig config) {
        this.threshold = config.getThreshold();
    }

    @Override
    public List<OutputEvent> process(
        List<Map<String, Object>> batch,
        Map<String, Map<String, Object>> features,
        List<Map<String, Object>> windowBatch
    ) {
        List<OutputEvent> events = new ArrayList<>();
        for (Map<String, Object> record : batch) {
            Object userId = record.get("user_id");
            if (userId == null) {
                continue;
            }
            double score = threshold;
            OutputEvent event = OutputEvent.create(
                userId.toString(),
                score,
                Map.of("log_type", record.get("log_type")),
                "login_anomaly"
            );
            events.add(event);
        }
        return events;
    }
}
