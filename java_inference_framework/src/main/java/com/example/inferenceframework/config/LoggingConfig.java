package com.example.inferenceframework.config;

import com.fasterxml.jackson.annotation.JsonProperty;

public class LoggingConfig {
    @JsonProperty("level")
    private String level;

    public String getLevel() {
        return level == null ? "INFO" : level;
    }
}
