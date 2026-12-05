# syntax=docker/dockerfile:1.7
# CareerForge API image (Java 21, Spring Boot layered jar, non-root).
#
# Build from the careerforge/ directory:
#   docker build -f infra/docker/Dockerfile -t careerforge-api backend
# Multi-arch (Oracle A1 is arm64):
#   docker buildx build --platform linux/amd64,linux/arm64 -f infra/docker/Dockerfile -t ghcr.io/<owner>/careerforge-api backend
#
# Restricted networks only: BUILD_JAVA_OPTS passes proxy settings to Gradle, and the optional secret `extra_ca`
# (a PEM bundle) is added to the build JDK's trust store, e.g. for a TLS-inspecting proxy:
#   docker build --network host --build-arg BUILD_JAVA_OPTS="-Dhttps.proxyHost=... -Dhttps.proxyPort=..." \
#                --secret id=extra_ca,src=/path/ca.pem ...

FROM eclipse-temurin:21-jdk AS build
ARG BUILD_JAVA_OPTS=""
ENV JAVA_TOOL_OPTIONS=${BUILD_JAVA_OPTS}
WORKDIR /src
RUN --mount=type=secret,id=extra_ca,required=false \
    if [ -s /run/secrets/extra_ca ]; then \
      mkdir -p /tmp/ca && cd /tmp/ca && \
      awk '/BEGIN CERTIFICATE/{n++} n{print > ("c" n ".pem")}' /run/secrets/extra_ca && \
      for f in c*.pem; do keytool -importcert -noprompt -cacerts -storepass changeit -alias "extra-$f" -file "$f" >/dev/null; done; \
    fi
COPY gradlew settings.gradle.kts build.gradle.kts gradle.properties ./
COPY gradle gradle
RUN --mount=type=cache,target=/root/.gradle ./gradlew --no-daemon -q dependencies > /dev/null
COPY src src
RUN --mount=type=cache,target=/root/.gradle ./gradlew --no-daemon -q bootJar -x test \
 && java -Djarmode=tools -jar build/libs/careerforge-api.jar extract --layers --launcher --destination /extracted

FROM eclipse-temurin:21-jre
RUN groupadd --system --gid 10001 app && useradd --system --uid 10001 --gid app --no-create-home --shell /usr/sbin/nologin app
WORKDIR /app
# least-frequently-changing layers first, so deploys usually ship only the application layer
COPY --from=build /extracted/dependencies/ ./
COPY --from=build /extracted/spring-boot-loader/ ./
COPY --from=build /extracted/snapshot-dependencies/ ./
COPY --from=build /extracted/application/ ./
USER 10001:10001
# Heap follows the container memory limit; SerialGC keeps the footprint small on 1-2 vCPU machines.
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=60 -XX:+UseSerialGC -XX:MaxMetaspaceSize=192m -XX:+ExitOnOutOfMemoryError -Djava.io.tmpdir=/tmp -Dpdfbox.fontcache=/tmp" \
    SPRING_PROFILES_ACTIVE=prod
EXPOSE 8080
# The JRE image has no curl/wget; bash's /dev/tcp is enough for a readiness probe.
HEALTHCHECK --interval=30s --timeout=5s --start-period=90s --start-interval=5s --retries=3 \
  CMD ["bash", "-c", "exec 3<>/dev/tcp/127.0.0.1/8080 && printf 'GET /actuator/health/readiness HTTP/1.0\\r\\n\\r\\n' >&3 && grep -q '\"UP\"' <&3"]
ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]
