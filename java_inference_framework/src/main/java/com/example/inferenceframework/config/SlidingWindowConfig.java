package com.example.inferenceframework.config;

import com.fasterxml.jackson.annotation.JsonProperty;

public class SlidingWindowConfig {
    @JsonProperty("enabled")
    private boolean enabled;

    @JsonProperty("window_size")
    private int windowSize;

    @JsonProperty("ttl_seconds")
    private Integer ttlSeconds;

    @JsonProperty("backend")
    private String backend;

    @JsonProperty("store_dir")
    private String storeDir;

    public boolean isEnabled() {
        return enabled;
    }

    public int getWindowSize() {
        return windowSize == 0 ? 10 : windowSize;
    }

    public Integer getTtlSeconds() {
        return ttlSeconds;
    }

    public String getBackend() {
        return backend == null ? "in_memory" : backend;
    }

    public String getStoreDir() {
        return storeDir == null ? "sliding_window_store" : storeDir;
    }
}
