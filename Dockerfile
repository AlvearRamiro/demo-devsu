# Build the jar
FROM amazoncorretto:21-al2023 AS build
WORKDIR /app
RUN dnf install -y findutils
COPY . .
RUN ./gradlew bootJar --no-daemon

# Run the jar
FROM amazoncorretto:21-al2023-headless
COPY --from=build /app/build/libs/*.jar /app.jar
USER 1000
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
