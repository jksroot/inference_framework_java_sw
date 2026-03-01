package com.example.inferenceframework.models;

import com.example.inferenceframework.config.ModelConfig;
import java.util.Locale;

public class ModelRegistry {
    public ModelInterface loadModel(String modelName, ModelConfig config) {
        if (modelName == null) {
            throw new IllegalArgumentException("Model name is required");
        }
        String key = modelName.toLowerCase(Locale.ROOT);
        return switch (key) {
            case "login_anomaly" -> new LoginAnomalyModel(config);
            case "data_exfil" -> new DataExfilModel(config);
            default -> throw new IllegalArgumentException("Unknown model: " + modelName);
        };
    }
}
