package com.example.inferenceframework.kafka;

import com.example.inferenceframework.config.FrameworkConfig;
import com.example.inferenceframework.output.OutputEvent;
import com.example.inferenceframework.processing.LogProcessor;
import com.example.inferenceframework.schema.SchemaValidator;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;

public class KafkaConsumerWorker {
    private final KafkaConsumer<String, String> consumer;
    private final SchemaValidator schemaValidator;
    private final LogProcessor logProcessor;
    private final String topic;
    private final String schemaName;
    private final int batchSize;
    private final Duration pollTimeout;
    private final ObjectMapper mapper = new ObjectMapper();

    public KafkaConsumerWorker(
        FrameworkConfig config,
        SchemaValidator schemaValidator,
        LogProcessor logProcessor,
        String topic,
        String schemaName
    ) {
        this.schemaValidator = schemaValidator;
        this.logProcessor = logProcessor;
        this.topic = topic;
        this.schemaName = schemaName;
        this.batchSize = config.getKafka().getBatchSize();
        this.pollTimeout = Duration.ofMillis((long) (config.getKafka().getPollTimeout() * 1000));
        this.consumer = new KafkaConsumer<>(Map.of(
            ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, config.getKafka().getBootstrapServers(),
            ConsumerConfig.GROUP_ID_CONFIG, config.getKafka().getGroupId(),
            ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, config.getKafka().getAutoOffsetReset(),
            ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, config.getKafka().isEnableAutoCommit(),
            ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName(),
            ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName()
        ));
    }

    public void start(ConsumerCallback callback) {
        consumer.subscribe(List.of(topic));
        while (true) {
            ConsumerRecords<String, String> records = consumer.poll(pollTimeout);
            if (records.isEmpty()) {
                continue;
            }
            List<Map<String, Object>> batch = new ArrayList<>();
            for (ConsumerRecord<String, String> record : records) {
                JsonNode payload = parse(record.value());
                if (payload == null) {
                    continue;
                }
                JsonNode validated = schemaValidator.validate(schemaName, payload);
                if (validated != null) {
                    Map<String, Object> map = mapper.convertValue(validated, Map.class);
                    batch.add(map);
                }
                if (batch.size() >= batchSize) {
                    break;
                }
            }
            if (!batch.isEmpty()) {
                List<OutputEvent> events = logProcessor.processBatch(batch);
                if (!events.isEmpty()) {
                    callback.handle(events);
                }
                consumer.commitSync();
            }
        }
    }

    private JsonNode parse(String payload) {
        try {
            return mapper.readTree(payload);
        } catch (Exception ex) {
            return null;
        }
    }

    public interface ConsumerCallback {
        void handle(List<OutputEvent> events);
    }
}
