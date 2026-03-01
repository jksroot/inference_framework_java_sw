package com.example.inferenceframework;

import com.example.inferenceframework.config.ConfigLoader;
import com.example.inferenceframework.config.FrameworkConfig;
import com.example.inferenceframework.config.ModelConfig;
import com.example.inferenceframework.config.SlidingWindowConfig;
import com.example.inferenceframework.features.FeatureStore;
import com.example.inferenceframework.kafka.KafkaConsumerWorker;
import com.example.inferenceframework.kafka.KafkaProducerWorker;
import com.example.inferenceframework.models.ModelInterface;
import com.example.inferenceframework.models.ModelRegistry;
import com.example.inferenceframework.processing.LogProcessor;
import com.example.inferenceframework.schema.SchemaValidator;
import com.example.inferenceframework.slidingwindow.FileSlidingWindowStore;
import com.example.inferenceframework.slidingwindow.InMemorySlidingWindowStore;
import com.example.inferenceframework.slidingwindow.SlidingWindowStore;
import java.nio.file.Path;
import java.util.List;

public class FrameworkRunner {
    public void run(String[] args) {
        try {
            String modelName = parseModelName(args);
            FrameworkConfig config = new ConfigLoader().load("configs/config.yaml");
            if (modelName == null || modelName.isBlank()) {
                modelName = config.getDefaultModelName();
            }
            ModelConfig modelConfig = config.getModelConfig(modelName);
            if (modelConfig == null) {
                throw new IllegalArgumentException("Unknown model: " + modelName);
            }
            FeatureStore featureStore = new FeatureStore(config.getFeatures().getPath());
            SchemaValidator schemaValidator = new SchemaValidator(
                List.of("app_log_type_login", "app_log_type_exfil"),
                config.getSchemas().getBasePath()
            );
            ModelInterface model = new ModelRegistry().loadModel(modelName, modelConfig);
            SlidingWindowStore slidingWindowStore = createSlidingWindowStore(modelConfig.getSlidingWindow());
            LogProcessor logProcessor = new LogProcessor(featureStore, model, slidingWindowStore);
            KafkaProducerWorker producer = new KafkaProducerWorker(config);
            KafkaConsumerWorker consumer = new KafkaConsumerWorker(
                config,
                schemaValidator,
                logProcessor,
                modelConfig.getTopic(),
                modelConfig.getSchemaName()
            );
            String finalModelName = modelName;
            consumer.start(events -> {
                producer.send(events);
                System.out.println("Produced " + events.size() + " events for model " + finalModelName);
            });
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    private String parseModelName(String[] args) {
        if (args == null) {
            return null;
        }
        for (int i = 0; i < args.length; i++) {
            if ("--model-name".equals(args[i]) && i + 1 < args.length) {
                return args[i + 1];
            }
        }
        return null;
    }

    private SlidingWindowStore createSlidingWindowStore(SlidingWindowConfig config) throws Exception {
        if (config == null || !config.isEnabled()) {
            return null;
        }
        String backend = config.getBackend();
        if ("file".equalsIgnoreCase(backend)) {
            return new FileSlidingWindowStore(Path.of(config.getStoreDir()), config.getWindowSize(), config.getTtlSeconds());
        }
        return new InMemorySlidingWindowStore(config.getWindowSize(), config.getTtlSeconds());
    }
}
