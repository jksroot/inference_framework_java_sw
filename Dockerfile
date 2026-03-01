# Build stage
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app
COPY java_inference_framework/pom.xml .
RUN mvn dependency:go-offline
COPY java_inference_framework/src ./src
RUN mvn test
RUN mvn package -DskipTests

# Run stage
FROM eclipse-temurin:17-jre
WORKDIR /app

# ARG for model name per deployment
ARG MODEL_NAME=login_anomaly
ENV MODEL_NAME=${MODEL_NAME}

COPY --from=build /app/target/inference-framework-1.0.0-shaded.jar app.jar

# Run the Java application
ENTRYPOINT ["java", "-jar", "app.jar", "--model-name", "${MODEL_NAME}"]
