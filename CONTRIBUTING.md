# Guía de contribución

## Requisitos

- Java 25
- Maven 3.9+ (o el wrapper `./mvnw` incluido)
- Docker (para tests de integración con Testcontainers y build de imagen)

## Flujo de trabajo

1. Fork del repositorio
2. Crear rama desde `develop`: `git checkout -b feature/mi-cambio`
3. Commit siguiendo Conventional Commits: `feat:`, `fix:`, `docs:`, `refactor:`, `test:`, `chore:`
4. Push y crear PR contra `develop`
5. Asegurarse de que la CI pasa
6. Esperar review

## Convención de commits

```
<tipo>(<scope>): <descripción>

<body opcional>

<footer opcional>
```

Ejemplos:
- `feat(users): añadir endpoint DELETE`
- `fix(security): corregir XSS en formulario de login`
- `docs: actualizar README con instrucciones de Docker`

## Tests

```bash
./mvnw test        # Tests unitarios (H2 en memoria)
./mvnw verify      # Tests unitarios + integración (Testcontainers) + cobertura + análisis
```

> Los tests de integración usan `@Testcontainers(disabledWithoutDocker = true)`:
> si no hay un Docker compatible disponible, se **omiten** de forma elegante en
> lugar de fallar el build.

## Cobertura

La cobertura mínima requerida es:
- Líneas: 70%
- Ramas: 60%

El pipeline de CI (y `./mvnw verify`) falla automáticamente si no se cumplen.

## Análisis estático y seguridad

```bash
./mvnw spotbugs:check                          # Bugs potenciales
./mvnw dependency-check:check                   # CVEs en dependencias (requiere NVD_API_KEY)
./mvnw verify -Pci-fast                          # verify saltando SpotBugs y OWASP (rápido)
```

> **OWASP Dependency Check** descarga la base de datos NVD. Sin una
> `NVD_API_KEY` la API del NVD limita las peticiones (HTTP 429). Solicita una
> clave gratuita en <https://nvd.nist.gov/developers/request-an-api-key> y
> expórtala como variable de entorno, o configúrala como secret del repo en CI.
