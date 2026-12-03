# Build from the repository root (build context = root, the Maven project is multi-module):
#   docker build -f catalogue-service/Dockerfile -t furniture-shop/catalogue-service:local .

# ---------- Stage 1: build the jar and split it into layers ----------
FROM eclipse-temurin:21-jdk-noble AS builder
WORKDIR /build

# Maven wrapper and ALL module poms: Maven reads every <module> of the root pom, even with -pl
COPY mvnw pom.xml ./
COPY .mvn/ .mvn/
COPY catalogue-service/pom.xml catalogue-service/
COPY customer-app/pom.xml customer-app/
# Source code of this module only
COPY catalogue-service/src/ catalogue-service/src/

# Cache mount: /root/.m2 (dependencies + Maven downloaded by the wrapper) survives between builds,
# but is not part of the image. Tests are not run here: they run in "./mvnw verify" (later in CI).
RUN --mount=type=cache,target=/root/.m2 \
    ./mvnw --batch-mode -pl catalogue-service package -DskipTests

# Split the fat jar into layers (Spring Boot jarmode "tools"):
# extracted/{dependencies, spring-boot-loader, snapshot-dependencies, application}
RUN cp catalogue-service/target/catalogue-service-*.jar application.jar \
    && java -Djarmode=tools -jar application.jar extract --layers --destination extracted

# ---------- Stage 2: runtime image (JRE only, no Maven, no sources) ----------
FROM eclipse-temurin:21-jre-noble

# curl for the healthcheck in docker-compose.yml: a small native process, not a second JVM.
# --no-install-recommends + removing apt lists keeps the layer small.
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*

# Non-root system user: if the app is compromised, the attacker is not root in the container
RUN groupadd --system spring && useradd --system --gid spring --no-create-home spring

WORKDIR /application
# One COPY = one image layer, ordered from rarely to often changed.
# After a code change only the last layer (application, a few KB) is rebuilt and pushed.
COPY --from=builder /build/extracted/dependencies/ ./
COPY --from=builder /build/extracted/spring-boot-loader/ ./
COPY --from=builder /build/extracted/snapshot-dependencies/ ./
COPY --from=builder /build/extracted/application/ ./

# Files stay owned by root (read-only for the app), the process runs as "spring"
USER spring
# Documentation only: the port is published in docker-compose.yml
EXPOSE 18081
# application.jar here is a thin jar: app classes + references to the extracted libraries
ENTRYPOINT ["java", "-jar", "application.jar"]
