# Build the React frontend.
FROM node:20-alpine AS frontend-build
WORKDIR /frontend
COPY frontend/package*.json ./
RUN npm install --no-audit --no-fund
COPY frontend/ ./
RUN npm run build

# Package the Spring Boot backend with the built frontend served from the same origin.
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml ./
COPY src ./src
COPY --from=frontend-build /frontend/dist ./src/main/resources/static/
RUN mvn --batch-mode --no-transfer-progress clean package -DskipTests

# Small runtime image.
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
RUN useradd --system --uid 10001 --create-home careerflow \
    && mkdir -p /app/data \
    && chown -R careerflow:careerflow /app
COPY --from=build --chown=careerflow:careerflow /workspace/target/*.jar /app/careerflow.jar
USER careerflow
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "/app/careerflow.jar"]
