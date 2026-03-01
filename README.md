# Real-Time Inference Framework (Java)

A pluggable Java framework for real-time inference using Kafka, Jackson for JSON/YAML processing, and configurable models. This is a refactored version of the original Python framework.

## Features
- Kafka consumer with batch processing
- Dynamic JSON schema validation
- Feature vector loading from JSON per user_id
- Pluggable model interface for inference
- Config-driven, model-agnostic design
- Generates output events in fixed format
- Sliding window support (in-memory and file-based)

## Project Structure
```
java_inference_framework/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/com/example/inferenceframework/
│   │   │   ├── App.java
│   │   │   ├── FrameworkRunner.java
│   │   │   ├── config/
│   │   │   ├── kafka/
│   │   │   ├── models/
│   │   │   ├── processing/
│   │   │   └── slidingwindow/
│   │   └── resources/
│   │       ├── configs/
│   │       ├── schemas/
│   │       └── features/
```

## Setup
1. Build with Maven: `mvn -f java_inference_framework/pom.xml clean package`
2. Run with optional CLI: `java -jar java_inference_framework/target/inference-framework-1.0.0-shaded.jar --model-name login_anomaly`
   - Each model subscribes to its ONE topic; msgs conform to its schema.

## Docker
Build: `docker build --build-arg MODEL_NAME=login_anomaly -t inference-java .`
Run: `docker run --env KAFKA_BOOTSTRAP=... inference-java`
See Dockerfile for build and entrypoint details.
