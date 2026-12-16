# Evaluación Sumativa 3 – Semana 8

**Asignatura:** Desarrollo Backend II (PBY2202)  
**Estudiante:** Víctor Venegas Lindzay  
**Actividad:** Implementando de forma avanzada documentación en Microservicios con OpenAPI y HATEOAS

---

## 📂 Contenido de la Carpeta

- **[`backendpetsalud/`](./backendpetsalud/)**: Proyecto Spring Boot 3.3.6 completo con OpenAPI 3 (`springdoc-openapi`), HATEOAS (`EntityModel` / `CollectionModel`), Seguridad JWT + RBAC, base H2 autónoma, pruebas TDD/integración y especificación exportada [`openapi-petsalud.json`](./backendpetsalud/openapi-petsalud.json).
- **[`pby2202---formato-de-respuesta-forma-b-semana-8.md`](./pby2202---formato-de-respuesta-forma-b-semana-8.md)**: Informe técnico completo con evidencias, JSON `/v3/api-docs`, análisis HATEOAS y limitaciones de cobertura.
- **[`img/`](./img/)**: Capturas reales de Swagger UI, respuesta HAL+JSON con `_links`, consola `mvnw test` y reporte JaCoCo.
- **[`pby2202---pauta-de-evaluación-sumativa-semana-8.md`](./pby2202---pauta-de-evaluación-sumativa-semana-8.md)**: Rúbrica oficial de la evaluación.

---

## 🚀 Verificación Rápida

```powershell
cd backendpetsalud
.\mvnw.cmd clean test
.\mvnw.cmd spring-boot:run
```
Luego abre `http://localhost:8080/swagger-ui.html` o consulta `http://localhost:8080/v3/api-docs`.
