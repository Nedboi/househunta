# ---------- Build stage ----------
FROM eclipse-temurin:24-jdk AS build
WORKDIR /app

# Cache Maven wrapper distribution
COPY .mvn/ .mvn/
COPY mvnw ./
COPY mvnw.cmd ./
RUN chmod +x mvnw

COPY pom.xml ./
RUN ./mvnw -B dependency:go-offline

COPY src ./src
RUN ./mvnw -B clean package -DskipTests

# ---------- Runtime stage ----------
FROM eclipse-temurin:24-jre
WORKDIR /app

COPY --from=build /app/target/*.jar /app/

# Static frontend (webapp) served at the app root so the frontend and /api/v1
# share the same origin on Render / single-host deployments.
COPY webapp ./webapp

# Production profile + serve the webapp at the root. Spring Boot controllers
# (/api/v1/...) take precedence over static resource handling.
ENV SPRING_PROFILES_ACTIVE=prod
ENV SPRING_WEB_RESOURCES_STATIC_LOCATIONS=file:/app/webapp/

# Render injects the PORT environment variable; Spring Boot resolves
# server.port from ${PORT:8080} in application.properties.
EXPOSE 8080

# JVM tuned for a 512MB container (Render Hobby). Overridable via JAVA_TOOL_OPTIONS.
ENV JAVA_TOOL_OPTIONS="-XX:+UseSerialGC -XX:MaxRAMPercentage=40 -XX:InitialRAMPercentage=15 -XX:MaxMetaspaceSize=128m -XX:ReservedCodeCacheSize=48m -XX:MaxDirectMemorySize=32m -Xss256k -XX:+ExitOnOutOfMemoryError"
ENTRYPOINT ["sh", "-c", "java -jar /app/*.jar"]
