# Java Real-Time Inference Framework

This module is a Java/Kafka refactor of the Python inference framework. It uses Kafka clients, Jackson for JSON/YAML, and a JSON schema validator for event validation.

## Structure
- `src/main/java/com/example/inferenceframework`: core framework classes
- `src/main/resources/configs/config.yaml`: configuration
- `src/main/resources/schemas`: JSON schema definitions
- `src/main/resources/features`: feature store samples

## Running
1. Build: `mvn -f java_inference_framework/pom.xml clean package`
2. Run: `java -cp java_inference_framework/target/inference-framework-1.0.0.jar com.example.inferenceframework.App --model-name login_anomaly`

## Notes
- The consumer subscribes to a single topic per model.
- Sliding window backends include in-memory and file-based stores.
- Output events are produced to a shared output topic with DLQ fallback.
