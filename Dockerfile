# ═══════════════════════════════════════════════════════════
# Dockerfile multi-stage (Spring Boot 4 / Java 25)
#
# Stage 1 (builder): compila el JAR y lo extrae en capas.
# Stage 2 (runtime): imagen mínima JRE con las capas copiadas
#                    en orden de menor a mayor frecuencia de cambio,
#                    maximizando el cacheo de layers en Docker.
# ═══════════════════════════════════════════════════════════

FROM eclipse-temurin:25-jdk-alpine AS builder

WORKDIR /workspace

# Copiar primero el wrapper y el pom para cachear dependencias
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .

# Descargar dependencias offline (capa cacheada si el pom no cambia)
RUN ./mvnw dependency:go-offline -B -q

COPY src src

RUN ./mvnw package -DskipTests -B -q

# CORRECCIÓN Boot 4: layertools eliminado → jarmode=tools extract --layers
RUN java -Djarmode=tools \
    -jar target/spring-cicd-1.0.0.jar extract \
    --layers \
    --destination /workspace/extracted

# ── Runtime ──────────────────────────────────────────────────
FROM eclipse-temurin:25-jre-alpine AS runtime

# Build args: valores inyectados por GitHub Actions
ARG BUILD_NUMBER=local
ARG BUILD_TIME=unknown
ARG GIT_COMMIT=unknown
ARG GIT_BRANCH=unknown

LABEL org.opencontainers.image.title="Spring CICD Demo" \
      org.opencontainers.image.version="1.0.0" \
      org.opencontainers.image.authors="Cristian Hoffmann" \
      build.number="${BUILD_NUMBER}" \
      build.time="${BUILD_TIME}" \
      build.commit="${GIT_COMMIT}" \
      build.branch="${GIT_BRANCH}"

# Usuario no-root por seguridad
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

WORKDIR /app

# Copiar capas en orden de menor a mayor frecuencia de cambio
COPY --from=builder --chown=appuser:appgroup \
    /workspace/extracted/dependencies ./
COPY --from=builder --chown=appuser:appgroup \
    /workspace/extracted/spring-boot-loader ./
COPY --from=builder --chown=appuser:appgroup \
    /workspace/extracted/snapshot-dependencies ./
COPY --from=builder --chown=appuser:appgroup \
    /workspace/extracted/application ./

USER appuser

EXPOSE 8094

HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD wget --no-verbose --tries=1 --spider \
        http://localhost:8094/actuator/health || exit 1

# Variables de entorno del build inyectadas al runtime
ENV BUILD_NUMBER=${BUILD_NUMBER} \
    BUILD_TIME=${BUILD_TIME} \
    GIT_COMMIT=${GIT_COMMIT} \
    GIT_BRANCH=${GIT_BRANCH} \
    JAVA_OPTS="-Xmx512m -Xms256m" \
    SERVER_PORT=8094

# CORRECCIÓN Boot 4: java -jar directo sobre el JAR extraído, sin JarLauncher.
# Al copiar las capas, el contenido de 'application/' (el JAR ejecutable con
# Class-Path relativo a ./lib) queda en la raíz de /app.
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar spring-cicd-1.0.0.jar"]
