
# ==========================================
# Stage 1: Build application
# ==========================================
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

# Copy Maven configuration first
COPY pom.xml .

# Download dependencies
RUN mvn dependency:go-offline -B

# Copy source code
COPY src ./src

# Build Spring Boot application
RUN mvn clean package -DskipTests

# ==========================================
# Stage 2: Run application
# ==========================================
FROM eclipse-temurin:21-jre

WORKDIR /app

# Create non-root user
RUN useradd -r -u 10001 appuser

# Create upload directory
RUN mkdir -p /app/uploads && chown -R appuser:appuser /app

# Copy generated JAR
COPY --from=build /app/target/*.jar app.jar

# Set ownership
RUN chown appuser:appuser app.jar

USER appuser

# Render provides PORT dynamically
EXPOSE 8085

# Start Spring Boot application
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -Dserver.port=${PORT:-8085} -Dspring.profiles.active=${SPRING_PROFILES_ACTIVE:-prod} -jar app.jar"]
