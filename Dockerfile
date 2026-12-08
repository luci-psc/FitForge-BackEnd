# syntax=docker/dockerfile:1

FROM eclipse-temurin:26-jdk-alpine AS build

WORKDIR /workspace

# Dependencies land in a real layer rather than a BuildKit cache mount: mount
# contents are not exported by the GitHub Actions cache backend, so CI would
# re-download every jar on each run. As a layer, it survives as long as the
# build scripts are untouched.
ENV GRADLE_USER_HOME=/workspace/.gradle-home

COPY gradlew ./
COPY gradle gradle
COPY settings.gradle build.gradle gradle.properties ./

RUN chmod +x gradlew

RUN ./gradlew --no-daemon --quiet dependencies || true

COPY src src

RUN ./gradlew --no-daemon bootJar

# Filters out -plain.jar so this keeps working if the task ever becomes assemble.
RUN jar=$(find build/libs -name '*.jar' ! -name '*-plain.jar' | head -n1) && \
    test -n "$jar" && \
    cp "$jar" app.jar && \
    java -Djarmode=tools -jar app.jar extract --layers --launcher --destination extracted

FROM eclipse-temurin:26-jre-alpine AS runtime

RUN addgroup -S spring && adduser -S spring -G spring

WORKDIR /app

COPY --from=build --chown=spring:spring /workspace/extracted/dependencies/ ./
COPY --from=build --chown=spring:spring /workspace/extracted/spring-boot-loader/ ./
COPY --from=build --chown=spring:spring /workspace/extracted/snapshot-dependencies/ ./
COPY --from=build --chown=spring:spring /workspace/extracted/application/ ./

USER spring:spring

EXPOSE 8080

ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "org.springframework.boot.loader.launch.JarLauncher"]

