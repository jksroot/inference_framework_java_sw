package com.example.inferenceframework.config;

import com.fasterxml.jackson.annotation.JsonProperty;

public class SchemaConfig {
    @JsonProperty("base_path")
    private String basePath;

    public String getBasePath() {
        return basePath == null ? "schemas" : basePath;
    }
}
