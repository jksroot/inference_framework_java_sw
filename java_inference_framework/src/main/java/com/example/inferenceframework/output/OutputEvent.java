package com.example.inferenceframework.output;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public class OutputEvent {
    @JsonProperty("event_id")
    private String eventId;

    @JsonProperty("user_id")
    private String userId;

    @JsonProperty("model_id")
    private String modelId;

    @JsonProperty("timestamp")
    private String timestamp;

    @JsonProperty("score")
    private double score;

    @JsonProperty("data")
    private Map<String, Object> data;

    public OutputEvent() {
    }

    public OutputEvent(String eventId, String userId, String modelId, String timestamp, double score, Map<String, Object> data) {
        this.eventId = eventId;
        this.userId = userId;
        this.modelId = modelId;
        this.timestamp = timestamp;
        this.score = score;
        this.data = data;
    }

    public static OutputEvent create(String userId, double score, Map<String, Object> data, String modelId) {
        return new OutputEvent(
            UUID.randomUUID().toString(),
            userId,
            modelId == null ? "unknown_model" : modelId,
            Instant.now().toString(),
            score,
            data
        );
    }

    public String getEventId() {
        return eventId;
    }

    public String getUserId() {
        return userId;
    }

    public String getModelId() {
        return modelId;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public double getScore() {
        return score;
    }

    public Map<String, Object> getData() {
        return data;
    }
}
