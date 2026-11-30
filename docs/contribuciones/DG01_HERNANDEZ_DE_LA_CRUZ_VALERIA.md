# Evidencia de Contribución DG01: Demostración Final del Prototipo
**Integrante:** Valeria Hernández De la Cruz  
**Módulos Integrados:** M05-M07 y M14-M15 (Dossier de Arquitectura Hexagonal, Patrones GoF `v1.0` y Automatización CI con `SHA-256`)

## Resumen de la Contribución
En la entrega final del prototipo (`DG01 v1.0`), elaboré el dossier arquitectónico integral (`docs/arquitectura-patrones-v1.0.md`) y actualicé el diagrama UML del repositorio (`diagrama_venta.puml`) para reflejar el estado real consolidado de los módulos `M01-M15` (dos adaptadores primarios, núcleo hexagonal con patrones GoF y tres adaptadores secundarios), además de evolucionar `.github/workflows/ci.yml` para ejecutar `mvn --batch-mode clean verify`, calcular y publicar el resumen criptográfico `SHA-256` del artefacto `ventas-tcsw-1.0.0.jar` y comprobar en el smoke test E2E tanto `GET /api/version` como el rechazo controlado `409 Conflict`.

### Problema Resuelto
Los diagramas previos (`P05`/`P06`) solo representaban repositorios en memoria y no mostraban la convivencia real entre los clientes Angular/REST y Swing sobre Hibernate/PostgreSQL 16; asimismo, el flujo de CI debía enlazar el artefacto empaquetado con su checksum `SHA-256` conforme a `M15`.

### Solución Implementada y Evidencias
- **Dossier de Arquitectura y Patrones (`docs/arquitectura-patrones-v1.0.md` y `diagrama_venta.puml`):** Diagramas estructurales y de secuencia extremo a extremo, tabla de decisiones y consecuencias de `Factory`, `Strategy`, `Observer`, `Facade`, justificación del rechazo de `Singleton` y reglas ArchUnit.
- **Pipeline CI `v1.0` (`.github/workflows/ci.yml`):** Ejecución de `mvn --batch-mode clean verify`, generación de `ventas-tcsw.jar.sha256` adjunto al artefacto `ventas-tcsw-jar` y validación automatizada de `/api/version` (`1.0.0`), venta exitosa y fallo controlado `409` sin pérdida de consistencia en PostgreSQL.

### Declaración de Estados de Verificación
**VERIFICADO:** Ejecución exitosa de los 3 jobs en GitHub Actions sobre `1.0.0`, publicación del `.jar` junto con su `.sha256` y correspondencia exacta entre diagramas y clases reales verificadas con ArchUnit.  
**NO_VERIFICADO:** Despliegue continuo hacia servidores externos en la nube (fuera del alcance de seguridad de DG01).  
**PENDIENTE:** Ninguno.

### Trazabilidad en GitHub
- **Rama:** `feature/dg01-arquitectura-patrones-ci-sha256`
- **Issue:** https://github.com/maurihm/flujo-colaborativo-ventas/issues/91 (#91)
- **Pull Request (PR):** https://github.com/maurihm/flujo-colaborativo-ventas/pull/92 (#92)
- **Revisor Asignado:** Alejandro Lezama Aguilar (@Lez267)