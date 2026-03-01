package com.example.inferenceframework.config;

import com.fasterxml.jackson.annotation.JsonProperty;

public class FeatureConfig {
    @JsonProperty("path")
    private String path;

    public String getPath() {
        return path == null ? "features/user_features.json" : path;
    }
}
