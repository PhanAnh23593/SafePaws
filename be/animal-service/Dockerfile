FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN groupadd --system safepaws && useradd --system --gid safepaws safepaws \
    && mkdir -p /app/uploads && chown safepaws:safepaws /app/uploads
COPY --from=build /build/target/animal-service-0.0.1-SNAPSHOT.jar app.jar
USER safepaws
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
