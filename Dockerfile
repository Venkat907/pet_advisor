# Use Eclipse Temurin JDK 19
FROM eclipse-temurin:19-jdk-alpine AS build
WORKDIR /app

# Copy gradle files
COPY gradlew .
COPY gradle gradle
COPY build.gradle .
COPY settings.gradle .

# Make gradlew executable
RUN chmod +x gradlew

# Copy source code
COPY src src

# Build the JAR (skip tests for faster build)
RUN ./gradlew bootJar -x test --no-daemon

# Runtime stage
FROM eclipse-temurin:19-jre-alpine
WORKDIR /app

# Copy JAR from build stage (default Gradle output: build/libs/)
COPY --from=build /app/build/libs/*.jar app.jar

# Expose port (Render/Railway sets PORT env variable)
EXPOSE 8080

# Run the app
ENTRYPOINT ["sh", "-c", "java -jar -Dserver.port=${PORT:-8080} app.jar"]
