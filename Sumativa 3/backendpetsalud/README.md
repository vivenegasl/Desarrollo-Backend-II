# Clínica PetSalud - Backend REST (OpenAPI 3 + HATEOAS + JWT)

> **Evaluación Sumativa 3 (Semana 8) — Desarrollo Backend II (PBY2202)**  
> **Estudiante:** Víctor Venegas Lindzay  
> **Institución:** Duoc UC ONLINE

---

## 📋 Descripción General

Backend RESTful de **Clínica Veterinaria PetSalud** construido con **Spring Boot 3.3.6**, asegurando documentación contractual con **OpenAPI 3 (`springdoc-openapi`)**, hipermedia dinámica **HATEOAS (`EntityModel` / `CollectionModel`)**, autenticación **JWT (`JJWT 0.12.6`)** con RBAC (`CLIENTE`, `VETERINARIO`, `ADMIN`), base de datos H2 en memoria para ejecución inmediata y pruebas automatizadas con **JUnit 5**, **Mockito**, **MockMvc** y **JaCoCo**.

---

## 🔗 Navegación Hipermedia (HATEOAS) y OpenAPI

- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **Especificación OpenAPI 3 JSON:** `http://localhost:8080/v3/api-docs` (copia exportada en [`openapi-petsalud.json`](./openapi-petsalud.json))
- **Consola H2:** `http://localhost:8080/h2-console` (`jdbc:h2:mem:petsalud_db`, usuario `sa`, sin clave)

### Credenciales Precargadas (`DataInitializer`)
| Perfil | Email | Contraseña | Rol |
| :--- | :--- | :--- | :--- |
| Cliente | `cliente@petsalud.cl` | `Cliente123!` | `CLIENTE` |
| Veterinario | `veterinario@petsalud.cl` | `Vet123!` | `VETERINARIO` |
| Administrador | `admin@petsalud.cl` | `Admin123!` | `ADMIN` |

---

## 🚀 Compilación y Ejecución

```powershell
# Ejecutar las 28 pruebas unitarias TDD e integración real + reporte JaCoCo
.\mvnw.cmd clean test

# Iniciar el servidor en desarrollo (puerto 8080)
.\mvnw.cmd spring-boot:run
```

En Linux / macOS:
```bash
./mvnw clean test
./mvnw spring-boot:run
```

---

## 📁 Estructura del Código Fuente

- `config/` — `OpenApiConfig` (esquema `bearerAuth` JWT) y `DataInitializer`
- `controller/` — 9 controladores REST documentados con `@Tag`, `@Operation`, `@ApiResponses`
- `dto/` — `LoginRequest`, `RegisterRequest`, `AuthResponse`, `ErrorResponse`
- `entity/` — Entidades JPA con protección de serialización (`@JsonIgnore`, `WRITE_ONLY` en `password`)
- `exception/` — `GlobalExceptionHandler` (`400`, `404`, `409` JSON)
- `hateoas/` — 8 ensambladores `RepresentationModelAssembler` (`EntityModel` / `CollectionModel`)
- `repository/` — Repositorios Spring Data JPA
- `security/` — `SecurityConfig` + filtros/manejadores `jwt/` (`401` y `403`)
- `service/` — Reglas de negocio (validación de roles, conflicto horario, máquina de estados, ventas `@Transactional`)
- `src/test/java/` — 8 clases de prueba (28 tests totales: unitarios TDD + integración JWT/OpenAPI/HATEOAS)
