package com.example.inferenceframework.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FrameworkConfig {
    @JsonProperty("kafka")
    private KafkaConfig kafka;

    @JsonProperty("schemas")
    private SchemaConfig schemas;

    @JsonProperty("features")
    private FeatureConfig features;

    @JsonProperty("models")
    private Map<String, ModelConfig> models;

    @JsonProperty("logging")
    private LoggingConfig logging;

    public KafkaConfig getKafka() {
        return kafka;
    }

    public SchemaConfig getSchemas() {
        return schemas;
    }

    public FeatureConfig getFeatures() {
        return features;
    }

    public Map<String, ModelConfig> getModels() {
        return models;
    }

    public LoggingConfig getLogging() {
        return logging;
    }

    public String getDefaultModelName() {
        if (models == null || models.isEmpty()) {
            return "login_anomaly";
        }
        return models.keySet().iterator().next();
    }

    public ModelConfig getModelConfig(String modelName) {
        if (models == null) {
            return null;
        }
        return models.get(modelName);
    }
}
