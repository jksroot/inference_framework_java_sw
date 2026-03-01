package com.example.inferenceframework.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ModelConfig {
    @JsonProperty("topic")
    private String topic;

    @JsonProperty("schema_name")
    private String schemaName;

    @JsonProperty("threshold")
    private double threshold;

    @JsonProperty("model_params")
    private Map<String, Object> modelParams;

    @JsonProperty("sliding_window")
    private SlidingWindowConfig slidingWindow;

    @JsonProperty("anomaly_types")
    private java.util.List<String> anomalyTypes;

    public String getTopic() {
        return topic == null ? "app_logs" : topic;
    }

    public String getSchemaName() {
        return schemaName == null ? "app_log_type_login" : schemaName;
    }

    public double getThreshold() {
        return threshold;
    }

    public Map<String, Object> getModelParams() {
        return modelParams;
    }

    public SlidingWindowConfig getSlidingWindow() {
        return slidingWindow;
    }

    public java.util.List<String> getAnomalyTypes() {
        return anomalyTypes;
    }
}
