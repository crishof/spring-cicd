# Changelog

Todos los cambios notables se documentan aquí siguiendo
[Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/) y
[Semantic Versioning](https://semver.org/lang/es/).

## [Sin publicar]

### Añadido
- Pipeline de CI con GitHub Actions
- Pipeline de seguridad con OWASP Dependency Check y Trivy
- Pipeline de Docker Build & Push a GitHub Container Registry
- Cobertura de código con JaCoCo (mínimo 70% líneas / 60% ramas)
- Análisis estático con SpotBugs
- Dependabot para actualizaciones automáticas

## [1.0.0] - 2026-07-11

### Añadido
- Versión inicial del proyecto académico
- App minimalista de gestión de usuarios (entidad User, servicio, controllers REST)
- Endpoint `/api/build` que expone la información del build de CI
- Migraciones Flyway (esquema + seed data)
