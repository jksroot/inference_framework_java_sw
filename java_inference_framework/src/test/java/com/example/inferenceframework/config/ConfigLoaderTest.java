package com.example.inferenceframework.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;

public class ConfigLoaderTest {
    @Test
    void loadsConfigFromYaml() throws Exception {
        ConfigLoader loader = new ConfigLoader();
        FrameworkConfig config = loader.load("configs/config.yaml");

        assertNotNull(config);
        assertEquals("localhost:19092", config.getKafka().getBootstrapServers());
        assertNotNull(config.getModels().get("login_anomaly"));
        assertNotNull(config.getModels().get("data_exfil").getAnomalyTypes());
    }
}
