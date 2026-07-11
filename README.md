# Spring CI/CD

![CI Pipeline](https://github.com/crishof/spring-cicd/actions/workflows/ci.yml/badge.svg)
![Security Scan](https://github.com/crishof/spring-cicd/actions/workflows/security.yml/badge.svg)
![Docker Publish](https://github.com/crishof/spring-cicd/actions/workflows/docker-publish.yml/badge.svg)
![Java](https://img.shields.io/badge/Java-25-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.0-brightgreen)
![Coverage](https://img.shields.io/badge/coverage-93%25%20lines%20%2F%20100%25%20branches-success)

Proyecto académico **#13** de la serie. El foco **no es la aplicación** (una API
minimalista de usuarios), sino los **pipelines de CI/CD con GitHub Actions** que
la construyen, prueban, analizan, empaquetan y publican de forma automática.

---

## ¿Qué es CI/CD?

- **CI (Integración Continua):** cada cambio se integra y valida automáticamente
  (compilar, testear, medir cobertura, análisis estático) para detectar problemas
  cuanto antes.
- **CD (Entrega/Despliegue Continuo):** cada cambio validado produce un artefacto
  desplegable (una imagen Docker versionada) sin intervención manual.

Automatizar el pipeline elimina el "en mi máquina funciona", garantiza calidad
reproducible y acorta el ciclo de feedback.

---

## Tecnologías

| Área | Herramienta |
|------|-------------|
| Lenguaje / Framework | Java 25, Spring Boot 4.1.0 |
| Persistencia | Spring Data JPA, Hibernate, PostgreSQL 16, Flyway |
| Build | Maven (wrapper `./mvnw`) |
| CI/CD | GitHub Actions |
| Cobertura | JaCoCo + Codecov |
| Análisis estático | SpotBugs |
| Seguridad | OWASP Dependency Check, Trivy, Dependency Review, Dependabot |
| Tests | JUnit 5, Mockito, Testcontainers, H2 |
| Contenedores | Docker (multi-stage, layered JAR), Docker Compose |
| Registry | GitHub Container Registry (ghcr.io) |

---

## Pipelines implementados

| Workflow | Trigger | Propósito |
|----------|---------|-----------|
| `ci.yml` | push / PR a `main`,`develop`; manual | Build, tests unitarios + integración, cobertura (gate 70/60), SpotBugs, artifacts, comentario de cobertura en PR |
| `security.yml` | push, PR, cron lunes 06:00 UTC, manual | OWASP Dependency Check, Dependency Review, Trivy secret scan |
| `docker-publish.yml` | push a `main`, tags `v*.*.*`, manual | Build multi-stage + push a ghcr.io con tags dinámicos, cache de layers, Trivy sobre la imagen |
| `release.yml` | tags `v*.*.*` | GitHub Release con changelog automático + JAR adjunto |

---

## Flujo del pipeline

```
Push / PR ──> GitHub ──> Actions
                          │
                          ├── ci.yml ............ build · test · coverage · spotbugs
                          ├── security.yml ...... OWASP · Trivy · dependency-review
                          ├── docker-publish.yml  build & push imagen (ghcr.io)
                          └── release.yml ....... tags v*.*.* ─> GitHub Release
```

### Etapas de `ci.yml`

```
Checkout ─> Setup Java 25 (+cache Maven) ─> Compile ─> Unit Tests ─>
Integration Tests (Testcontainers) ─> Coverage Gate (JaCoCo) ─>
Codecov Upload ─> SpotBugs ─> Publish Artifacts ─> Coverage comment en PR
```

---

## Cobertura y calidad

- Umbral mínimo: **70% de líneas, 60% de ramas** (obtenido: **93% / 100%**).
- El build **falla** si no se cumple (`jacoco:check` en la fase `verify`).
- Las clases sin lógica (entry point, config, entidades, DTOs) se excluyen de la
  medición vía `<configuration><excludes>` del plugin.
- Codecov comenta cada PR con el diff de cobertura.

```bash
./mvnw jacoco:report
open target/site/jacoco/index.html
```

---

## Seguridad

| Mecanismo | Qué hace | Cuándo |
|-----------|----------|--------|
| **OWASP Dependency Check** | CVEs en dependencias (falla si CVSS ≥ 7) | push + semanal |
| **Trivy** | Secrets en el repo y vulnerabilidades en la imagen Docker | push / PR |
| **Dependency Review** | Bloquea PRs que introducen deps vulnerables o licencias vetadas | PRs |
| **Dependabot** | PRs automáticos para actualizar Maven, Actions y Docker | semanal |

> **Nota OWASP:** la base NVD limita las peticiones anónimas (HTTP 429).
> Configura el secret `NVD_API_KEY` (gratis) para ejecuciones fiables; el
> workflow ya cachea la BD entre ejecuciones.

---

## Registry de imágenes

- **GitHub Container Registry** (`ghcr.io/crishof/spring-cicd`).
- Tags automáticos según el evento:
  - push a `main` → `:main`, `:sha-abc1234`
  - tag `v1.2.3` → `:1.2.3`, `:1.2`, `:1`, `:latest`
- **Cache de layers** en GitHub Actions (`type=gha`) para builds rápidos.
- Imagen multi-stage con **layered JAR de Boot 4** (`jarmode=tools extract --layers`)
  y usuario no-root. Tamaño final ≈ **280 MB** (stack completo: Tomcat + Hibernate +
  Flyway + driver PostgreSQL sobre `eclipse-temurin:25-jre-alpine`).

---

## Releases automáticos

- Crear un tag `v1.2.3` dispara `release.yml`:
  - Genera un **GitHub Release** con changelog auto-generado desde los commits.
  - Adjunta el **JAR** al release.
  - `docker-publish.yml` etiqueta la imagen como `:1.2.3` y `:latest`.

```bash
git tag v1.0.0
git push origin v1.0.0
```

---

## Setup requerido (para replicar)

Secrets a configurar en **Settings → Secrets and variables → Actions**:

| Secret | Obligatorio | Para qué |
|--------|-------------|----------|
| `GITHUB_TOKEN` | automático | Publicar en ghcr.io, crear releases, comentar PRs |
| `NVD_API_KEY` | recomendado | Evitar rate-limiting de OWASP (gratis) |
| `CODECOV_TOKEN` | opcional | Subir cobertura a codecov.io |

---

## Ejecutar localmente

```bash
# 1) Levantar PostgreSQL y correr la app desde el IDE / Maven
docker compose up -d postgres
./mvnw spring-boot:run

# 2) O levantar el stack completo (app + BD) con la imagen Docker
docker compose up -d --build

# 3) Probar
curl -s http://localhost:8094/actuator/health | python3 -m json.tool
curl -s http://localhost:8094/api/users       | python3 -m json.tool
curl -s http://localhost:8094/api/build       | python3 -m json.tool

# 4) Ejecutar el "pipeline" localmente
./mvnw verify                 # build + tests + cobertura + spotbugs + owasp
./mvnw verify -Pci-fast       # rápido: sin spotbugs ni owasp
./mvnw jacoco:report && open target/site/jacoco/index.html

docker compose down
```

Puertos dedicados: **app 8094**, **PostgreSQL 5443 → 5432**.

---

## Endpoints

| Método | Ruta | Descripción |
|--------|------|-------------|
| `GET` | `/api/users` | Listar usuarios |
| `GET` | `/api/users/{id}` | Obtener usuario por id |
| `POST` | `/api/users` | Crear usuario (valida y evita duplicados) |
| `GET` | `/api/build` | Info del build de CI (número, commit, branch) |
| `GET` | `/actuator/health` | Health check |

---

## Serie portfolio

| # | Proyecto | Descripción |
|---|----------|-------------|
| 01 | [java-oop-fundamentals](https://github.com/crishof/java-oop-fundamentals) | POO, generics, records, sealed classes, patrones |
| 02 | [java-collections-streams](https://github.com/crishof/java-collections-streams) | Collections Framework y Streams API |
| 03 | [spring-core-ioc](https://github.com/crishof/spring-core-ioc) | Spring Core, IoC, DI y AOP |
| 04 | [spring-rest-api](https://github.com/crishof/spring-rest-api) | REST API con Spring MVC y OpenAPI |
| 05 | [spring-jpa-hibernate](https://github.com/crishof/spring-jpa-hibernate) | JPA, Hibernate, relaciones y caché |
| 06 | [spring-data-jpa](https://github.com/crishof/spring-data-jpa) | Spring Data JPA, paginación y specs |
| 07 | [spring-security-jwt](https://github.com/crishof/spring-security-jwt) | Spring Security, JWT y OAuth2 |
| 08 | [spring-testing](https://github.com/crishof/spring-testing) | Testing profesional con JUnit y Testcontainers |
| 09 | [spring-async](https://github.com/crishof/spring-async) | @Async, CompletableFuture y Scheduling |
| 10 | [spring-rabbitmq](https://github.com/crishof/spring-rabbitmq) | Mensajería con RabbitMQ y AMQP |
| 11 | [spring-kafka](https://github.com/crishof/spring-kafka) | Event streaming con Apache Kafka |
| 12 | [spring-docker](https://github.com/crishof/spring-docker) | Containerización con Docker y Compose |
| 13 | [spring-cicd](https://github.com/crishof/spring-cicd) ← *este proyecto* | CI/CD con GitHub Actions |
| 14 | [ecommerce-layered-architecture](https://github.com/crishof/ecommerce-layered-architecture) | Monolito en capas (N-Tier) |
| 15 | [ecommerce-modular-monolith](https://github.com/crishof/ecommerce-modular-monolith) | Monolito modular por dominios |
| 16 | [ecommerce-hexagonal](https://github.com/crishof/ecommerce-hexagonal) | Arquitectura hexagonal (Ports & Adapters) |
| 17 | [ecommerce-clean-architecture](https://github.com/crishof/ecommerce-clean-architecture) | Clean Architecture (Uncle Bob) |
| 18 | [ecommerce-cqrs-event-sourcing](https://github.com/crishof/ecommerce-cqrs-event-sourcing) | CQRS y Event Sourcing |
| 19 | [ecommerce-microservices](https://github.com/crishof/ecommerce-microservices) | Microservicios con Spring Cloud |
| 20 | [ecommerce-saga-pattern](https://github.com/crishof/ecommerce-saga-pattern) | Saga Pattern y transacciones distribuidas |
| 21 | [ecommerce-observability](https://github.com/crishof/ecommerce-observability) | Observabilidad con Prometheus y Grafana |

---
_Autor: **Cristian Hoffmann** — Proyecto académico Java 25 / Spring Boot 4.1.0._
