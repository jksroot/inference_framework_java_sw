package com.example.inferenceframework.config;

import com.fasterxml.jackson.annotation.JsonProperty;

public class KafkaConfig {
    @JsonProperty("bootstrap_servers")
    private String bootstrapServers;

    @JsonProperty("group_id")
    private String groupId;

    @JsonProperty("auto_offset_reset")
    private String autoOffsetReset;

    @JsonProperty("enable_auto_commit")
    private boolean enableAutoCommit;

    @JsonProperty("batch_size")
    private int batchSize;

    @JsonProperty("poll_timeout")
    private double pollTimeout;

    @JsonProperty("output_topic")
    private String outputTopic;

    @JsonProperty("dlq_topic")
    private String dlqTopic;

    public String getBootstrapServers() {
        return bootstrapServers;
    }

    public String getGroupId() {
        return groupId;
    }

    public String getAutoOffsetReset() {
        return autoOffsetReset;
    }

    public boolean isEnableAutoCommit() {
        return enableAutoCommit;
    }

    public int getBatchSize() {
        return batchSize;
    }

    public double getPollTimeout() {
        return pollTimeout;
    }

    public String getOutputTopic() {
        return outputTopic;
    }

    public String getDlqTopic() {
        return dlqTopic;
    }
}
