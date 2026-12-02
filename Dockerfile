# syntax=docker/dockerfile:1
# Stage 1: build the jar
#   A full JDK is needed here (javac, the Gradle daemon, annotation processing
#   for Lombok). This stage is thrown away - nothing from it ships except the
#   files we explicitly copy forward in stage 2.
FROM eclipse-temurin:26-jdk-alpine AS build

WORKDIR /workspace

# Copy ONLY the build definition first, before any source code.
# Docker caches each instruction as a layer and reuses that layer whenever its
# inputs are byte-identical. By copying build.gradle/settings.gradle/the wrapper
# on their own, the expensive dependency-download layer below stays cached when
# you edit a .java file - which is every build, in practice.
COPY gradlew ./
COPY gradle gradle
COPY settings.gradle build.gradle ./

# Git on Windows does not preserve the Unix execute bit, so gradlew may arrive
# non-executable. Cheaper to fix than to debug "permission denied".
RUN chmod +x gradlew

# Gradle distribution and the module cache.
# `|| true`: the `dependencies` task only pre-warms the cache. If it fails for a
# reason unrelated to downloading (a report-formatting quirk, say), we would
# rather continue and let the real build below report the actual error.
RUN --mount=type=cache,target=/root/.gradle \
    ./gradlew --no-daemon --quiet dependencies || true

COPY srs src

# Build the executable jar.
# Note there is no `-x test`: `bootJar` depends on `classes` (main only),
# never on the `test` task, so tests do not run here at all. That is deliberate - 3 of your 4 test classes start a Testcontainers Postgres, and there is no
# Docker daemon inside this build container. Tests belong on the host or in CI.
# (If you ever change this to `./gradlew build`, tests WILL run and WILL fail.)
RUN --mount=type=cache,target=/root/.gradle \
    ./gradlew --no-daemon bootJar


# Split the fat jar into layers, ordered by how often they change.
# A Spring Boot fat jar is one ~50MB file. If it ships as a single COPY, changing
# one line of Java invalidates all 50MB. `jarmode=tools extract --layers` splits
# it into: dependencies (changes when build.gradle changes), spring-boot-loader
# (basically never), snapshot-dependencies, and application (your code - a few
# hundred KB). Stage 2 copies them as four separate layers, so a code change
# rebuilds and re-pushes only the small one.

# `cp build/libs/*.jar app.jar` normalises the name so the next command does not depend on the version string in build.gradle.
# If the flags are ever rejected, run java -Djarmode=tools -jar app.jar extract --help
# inside the image to see the exact options your Boot version offers.
RUN cp build/libs/*.jar app.jar && \
    java -Djarmode=tools -jar app.jar extract --layers --launcher --destination extracted

FROM eclipse-temurin:26-jre-alpine AS runtime

# Run as a non-root user. If the process is ever compromised it does not own the
# container filesystem. Alpine's addgroup/adduser take -S for "system user".
RUN addgroup -S spring && adduser -S spring -G spring

WORKDIR /app

# Order matters: least-volatile layer first, so the cached ones sit underneath.
COPY --from=build --chown=spring:spring /workspace/extracted/dependencies/ ./
COPY --from=build --chown=spring:spring /workspace/extracted/spring-boot-loader/ ./
COPY --from=build --chown=spring:spring /workspace/extracted/snapshot-dependencies/ ./
COPY --from=build --chown=spring:spring /workspace/extracted/application/ ./

USER spring:spring

# Documentation only - it does not publish anything. Publishing happens in
# compose via `ports:`. Still worth stating so `docker inspect` tells the truth.
EXPOSE 8080

# JarLauncher, not `java -jar`: the jar has been exploded into directories, so
# there is no jar to launch. This is Boot's own launcher class, and the package
# changed in Boot 3.2 - `org.springframework.boot.loader.launch.JarLauncher` is
# the current one.
#
# -XX:MaxRAMPercentage=75: the JVM sizes the heap from the cgroup memory limit,
# not the host's RAM. Without this it claims 25% of the limit by default and
# wastes the rest. 75% leaves room for metaspace, thread stacks and direct
# buffers.
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "org.springframework.boot.loader.launch.JarLauncher"]

