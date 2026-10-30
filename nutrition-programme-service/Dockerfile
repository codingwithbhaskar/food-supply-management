# syntax=docker/dockerfile:1.7
# ============================================================
#  nutrition-programme-service
#    application port : 8086
#    management port  : 9086  (Actuator, internal only)
# ============================================================
# A two-stage build. Stage 1 compiles the project with Maven.
# Stage 2 copies only the finished JAR into a clean image that
# has just the Java runtime, so the final image carries no
# source code and no build tools.
# ============================================================

# ---------- Stage 1: build ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

COPY pom.xml .
COPY src ./src

# --mount=type=cache keeps /root/.m2 on the host between builds,
# shared by every service. The first build fills it; after that a
# dependency is never downloaded twice, and a rebuild finishes in
# seconds instead of three minutes.
#
# "mvn dependency:go-offline" used to run here, on its own layer.
# It has been removed on purpose: it was the step that failed when
# Maven Central dropped the connection, it never fetched quite
# everything anyway, and the cache mount does its job better.
RUN --mount=type=cache,target=/root/.m2,sharing=locked \
    mvn clean package -DskipTests -B

# ---------- Stage 2: run ----------
FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

# 8086 serves the API.
# 9086 serves Actuator. It is deliberately NOT published to the
# host in docker-compose.yml, so it exists only on the private
# Docker network -- reachable by the health check below and by
# "docker exec", and by nobody outside.
EXPOSE 8086
EXPOSE 9086

# Docker runs this command to decide whether the container is
# healthy. It asks the readiness probe, which reports DOWN when
# the service cannot actually serve requests -- not merely whether
# the process still exists.
#
#   --start-period=120s grace while Spring Boot starts. Eleven JVMs
#                       Failures during it do not count against
#                       --retries, so a slow start is not a failure.
#   --interval=15s      how often to check once running
#   --timeout=3s        a check that hangs this long counts as failed
#   --retries=5         consecutive failures before "unhealthy"
#
# "curl -f" exits non-zero on any HTTP error status, which is the
# signal Docker reads. Inside a container, localhost means this
# container, so this never leaves it.
HEALTHCHECK --interval=15s --timeout=3s --start-period=120s --retries=5 \
    CMD curl -fsS http://localhost:9086/actuator/health/readiness || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]
