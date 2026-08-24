# ================================
# Stage 1: Build (Gradle)
# ================================
FROM eclipse-temurin:21-jdk-alpine AS builder

WORKDIR /app

# Gradle wrapper files
COPY gradlew .
COPY gradle gradle
COPY build.gradle .
COPY settings.gradle .

RUN chmod +x gradlew

# Dependency cache
RUN ./gradlew dependencies --no-daemon || true

# Source code
COPY src src

# Build jar
RUN --mount=type=cache,target=/root/.gradle ./gradlew clean build -x test --no-daemon

# ================================
# Stage 2: Run
# ================================
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# non-root user
RUN addgroup -S finflow && adduser -S finflow -G finflow
USER finflow

# jar ni copy qilamiz
COPY --from=builder /app/build/libs/*.jar app.jar

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "app.jar"]