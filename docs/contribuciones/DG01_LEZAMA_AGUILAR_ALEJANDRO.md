# Evidencia de Contribución DG01: Demostración Final del Prototipo
**Integrante:** Alejandro Lezama Aguilar  
**Módulos Integrados:** M01–M15 (Promoción `v1.0`, Consulta de Versión, Integración Escritorio Swing + Web Angular + PostgreSQL 16 e Imágenes Versionadas)

## Resumen de la Contribución
En el cierre del prototipo (`DG01 — v1.0`), promoví de manera consistente todos los descriptores del sistema de `1.0.0-rc` a la versión estable `1.0.0` generando el artefacto final `target/ventas-tcsw-1.0.0.jar`, implementé el endpoint `GET /version` (`SistemaInfoRestController` y `VersionResponseDto`) documentado en `docs/openapi.yaml`, ajusté la actualización inmediata de inventario en memoria y repintado en `VentaSwingController` / `MainFrame` para demostrar el cliente de escritorio Java Swing operando en paralelo con Angular sobre la misma base PostgreSQL 16, y asigné etiquetas semánticas explícitas `1.0.0` a las imágenes de `docker-compose.yml`.

### Problema Resuelto
Para la demostración final `v1.0` se requería retirar el sufijo de pre-lanzamiento `-rc`, disponer de una consulta verificable de versión activa desde la API/proxy, evitar depender de etiquetas implícitas `:latest` en las imágenes de contenedores y reflejar de inmediato el descuento de existencias en la tabla gráfica de Swing al confirmar una venta persistida en PostgreSQL.

### Solución Implementada y Evidencias
- **Promoción SemVer `1.0.0` (`pom.xml`, `package.json`, `sonar-project.properties`, `docs/openapi.yaml`):** Empaquetado verificable `target/ventas-tcsw-1.0.0.jar` con su resumen criptográfico `SHA-256`.
- **Consulta de Versión (`SistemaInfoRestController` y `SistemaInfoRestControllerTest`):** Respuesta `200 OK` en `/version` y `/api/version` indicando artefacto `ventas-tcsw`, versión `1.0.0` y estado `UP`.
- **Doble Adaptador Primario sobre PostgreSQL (`MainFrame` y `VentaSwingController`):** Sincronización visual inmediata en `JTable` al confirmar ventas asíncronas con `SwingWorker`, permitiendo demostrar Web Angular y Escritorio Swing compartiendo el mismo núcleo hexagonal y PostgreSQL 16.
- **Identidad de Imágenes Docker (`docker-compose.yml`):** Etiquetado explícito `tcsw-ventas-api:1.0.0` y `tcsw-ventas-frontend:1.0.0` con healthchecks encadenados.

### Declaración de Estados de Verificación
- **VERIFICADO:** Construcción limpia con `mvn --batch-mode clean verify` (82 pruebas JUnit en verde), checksum `SHA-256` de `ventas-tcsw-1.0.0.jar`, respuesta `200 OK` en `http://localhost:4200/api/version` y operación simultánea de Angular y Swing contra PostgreSQL 16.
- **NO_VERIFICADO:** Despliegue en nube pública externa (restringido conforme a los lineamientos de seguridad de M15).
- **PENDIENTE:** Migraciones incrementales con Flyway y autenticación JWT (documentados como evolución posterior a `v1.0`).

### Trazabilidad en GitHub
- **Rama:** `feature/dg01-release-v1-version-swing-docker`
- **Issue:** https://github.com/maurihm/flujo-colaborativo-ventas/issues/89 (#89)
- **Pull Request (PR):** https://github.com/maurihm/flujo-colaborativo-ventas/pull/90 (#90)
- **Revisora Asignada:** Valeria Hernández De la Cruz (@valux0)
