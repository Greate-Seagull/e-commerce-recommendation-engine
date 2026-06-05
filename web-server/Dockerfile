FROM maven:3.9.16-eclipse-temurin-21 AS builder
WORKDIR /app
COPY pom.xml .
COPY web-server/pom.xml web-server/
COPY common-models/pom.xml common-models/
COPY collaborative-recommender/pom.xml collaborative-recommender/
RUN mvn dependency:go-offline -B -pl web-server -am --no-transfer-progress

COPY web-server/src web-server/src/
COPY common-models/src common-models/src/
COPY collaborative-recommender/src collaborative-recommender/src/
RUN mvn package -DskipTests -B -pl web-server -am --no-transfer-progress

FROM eclipse-temurin:21-jre-jammy AS extractor
WORKDIR /app
COPY --from=builder /app/web-server/target/*.jar app.jar
RUN java -Djarmode=layertools -jar app.jar extract

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
RUN groupadd --system appgroup && \
    useradd --system --gid appgroup appuser

COPY --from=extractor /app/dependencies ./
COPY --from=extractor /app/spring-boot-loader ./
COPY --from=extractor /app/snapshot-dependencies ./
COPY --from=extractor /app/application ./

RUN chown -R appuser:appgroup /app
USER appuser

ENTRYPOINT ["java", \
    "-XX:+UseContainerSupport", \
    "-XX:MaxRAMPercentage=75.0", \
    "-XX:+ExitOnOutOfMemoryError", \
    "-Djava.security.egd=file:/dev/./urandom", \
    "org.springframework.boot.loader.launch.JarLauncher"]