# syntax=docker/dockerfile:1
# Build stage: Gradle wrapper (checksum-verified distribution), boot jar, extracted for fast startup.
FROM eclipse-temurin:25-jdk AS build
WORKDIR /src
COPY . .
RUN sh gradlew --no-daemon :api:bootJar \
    && java -Djarmode=tools -jar api/build/libs/app.jar extract --destination /app

# Runtime stage: distroless (no shell, no package manager), runs as non-root (uid 65532).
FROM gcr.io/distroless/java25-debian13:nonroot
WORKDIR /app
COPY --from=build /app /app
ENV SERVER_PORT=8080 \
    LOGGING_STRUCTURED_FORMAT_CONSOLE=ecs
EXPOSE 8080
USER 65532
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app/app.jar"]
