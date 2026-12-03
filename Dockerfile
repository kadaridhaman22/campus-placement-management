# Multi-stage build keeps Maven and source code out of the runtime image.
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN mvn --batch-mode --no-transfer-progress clean package -DskipTests

FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
RUN useradd --system --uid 10001 --create-home careerflow \
    && mkdir -p /app/data \
    && chown -R careerflow:careerflow /app
COPY --from=build --chown=careerflow:careerflow /workspace/target/*.jar /app/careerflow.jar
USER careerflow
EXPOSE 8080
VOLUME ["/app/data"]
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "/app/careerflow.jar"]
