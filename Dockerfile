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

# Railway injects the PORT environment variable; Spring Boot resolves
# server.port from ${PORT:8080} in application.properties.
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "java -jar /app/*.jar"]
