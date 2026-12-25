# Stage 1: Build with Maven and Java 21
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Lightweight runtime image
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
COPY src/main/resources/web ./src/main/resources/web

EXPOSE 8080
CMD ["java", "-cp", "app.jar", "io.github.adlerauge.workshop.WebMain", "--port", "8080", "--elves", "4", "--gifts", "60"]