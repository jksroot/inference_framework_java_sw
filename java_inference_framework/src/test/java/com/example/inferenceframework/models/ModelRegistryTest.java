package com.example.inferenceframework.models;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.inferenceframework.config.ModelConfig;
import org.junit.jupiter.api.Test;

public class ModelRegistryTest {
    @Test
    void loadsKnownModel() {
        ModelRegistry registry = new ModelRegistry();
        ModelInterface model = registry.loadModel("login_anomaly", new ModelConfig());
        assertTrue(model instanceof LoginAnomalyModel);
    }
}
