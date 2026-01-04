FROM eclipse-temurin:21-jdk AS builder

WORKDIR /app

ARG VITE_AI_SERVICE_URL=http://localhost:8001

ENV VITE_AI_SERVICE_URL=$VITE_AI_SERVICE_URL

COPY gradlew ./
COPY gradle ./gradle
COPY build.gradle.kts settings.gradle.kts ./

RUN chmod +x gradlew

COPY src ./src
RUN ./gradlew bootJar --no-daemon

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=builder /app/build/libs/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "/app/app.jar"]