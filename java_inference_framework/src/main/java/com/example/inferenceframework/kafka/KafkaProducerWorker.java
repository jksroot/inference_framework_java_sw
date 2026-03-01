package com.example.inferenceframework.kafka;

import com.example.inferenceframework.config.FrameworkConfig;
import com.example.inferenceframework.output.OutputEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;

public class KafkaProducerWorker {
    private final KafkaProducer<String, String> producer;
    private final ObjectMapper mapper = new ObjectMapper();
    private final String outputTopic;
    private final String dlqTopic;

    public KafkaProducerWorker(FrameworkConfig config) {
        this.outputTopic = config.getKafka().getOutputTopic();
        this.dlqTopic = config.getKafka().getDlqTopic();
        this.producer = new KafkaProducer<>(Map.of(
            ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, config.getKafka().getBootstrapServers(),
            ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName(),
            ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName()
        ));
    }

    public void send(List<OutputEvent> events) {
        for (OutputEvent event : events) {
            sendWithRetry(event, 3);
        }
        producer.flush();
    }

    private void sendWithRetry(OutputEvent event, int maxRetries) {
        String payload;
        try {
            payload = mapper.writeValueAsString(event);
        } catch (JsonProcessingException ex) {
            return;
        }
        boolean success = false;
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                producer.send(new ProducerRecord<>(outputTopic, payload)).get();
                success = true;
                break;
            } catch (Exception ex) {
                if (attempt == maxRetries) {
                    sendToDlq(payload);
                }
            }
        }
        if (!success) {
            sendToDlq(payload);
        }
    }

    private void sendToDlq(String payload) {
        try {
            producer.send(new ProducerRecord<>(dlqTopic, payload)).get();
        } catch (Exception ex) {
            // swallow
        }
    }
}
