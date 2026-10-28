# ============================================================
#  nutrition-programme-service  --  listens on port 8086
# ============================================================
# This is a two-stage build.
#   Stage 1 compiles the project with Maven.
#   Stage 2 copies only the finished JAR into a clean image
#           that has just the Java runtime.
# Result: the final image is about one third of the size and
# contains no source code and no build tools.
# ============================================================

# ---------- Stage 1: build ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copy only the pom first, so Docker can cache the dependency
# download. If pom.xml has not changed since the last build,
# Docker reuses this layer and does not download all the
# dependencies again. This saves several minutes per build.
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Now copy the source code and build the JAR.
# Tests are skipped because this image is for packaging.
COPY src ./src
RUN mvn clean package -DskipTests -B

# ---------- Stage 2: run ----------
FROM eclipse-temurin:21-jre
WORKDIR /app

# Copy just the finished JAR out of the build stage above.
# Everything else from stage 1 (Maven, the source code, the
# downloaded dependency cache) is thrown away.
COPY --from=build /app/target/*.jar app.jar

# Documents which port this service listens on. The real port
# mapping to your Windows machine happens later, in
# docker-compose.yml.
EXPOSE 8086

ENTRYPOINT ["java", "-jar", "app.jar"]
