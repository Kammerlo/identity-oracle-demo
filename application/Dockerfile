# Multi-stage Dockerfile to build the Spring Boot application and produce a minimal runtime image

FROM openjdk:21-jdk-slim AS builder
WORKDIR /workspace
COPY . /workspace
# Install minimal build dependencies
RUN apt-get update && apt-get install -y findutils && rm -rf /var/lib/apt/lists/*
RUN ./gradlew clean -x test build

# Runtime image
FROM openjdk:21-jdk-slim
WORKDIR /app

# Install libsodium system library so lazysodium can load it
RUN apt-get update && apt-get install -y libsodium23 && rm -rf /var/lib/apt/lists/*

# Copy the fat jar built by Spring Boot
COPY --from=builder /workspace/build/libs/*.jar app.jar

ENTRYPOINT ["java", "-jar", "/app/app.jar"]