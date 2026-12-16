# 🐾 Clínica PetSalud - Backend Integral (EFT Semana 9)

> **Evaluación Final Transversal (EFT) — Desarrollo Backend II (PBY2202)**  
> **Estudiante / Jefe de Proyecto:** Víctor José Venegas Lindzay  
> **Institución:** Duoc UC ONLINE

---

## 📋 Descripción de la Solución

Backend integral de **Clínica Veterinaria PetSalud** desarrollado sobre **Spring Boot 3.3.6** y **Java 17/21**, unificando los cuatro pilares de la asignatura:
1. **Microservicios y Reglas de Negocio Reales:** Gestión de citas (validación de disponibilidad horaria, máquina de estados y cancelación lógica), expedientes médicos (campos clínicos obligatorios y validación de rol veterinario), mascotas, inventario/ventas (`@Transactional` con acumulación automática de puntos de recompensa) y notificaciones.
2. **Seguridad Avanzada (Spring Security 6 + JWT HS256):** Autenticación stateless (`30 min` de expiración, secreto vía `${JWT_SECRET}`), cifrado **BCrypt (factor 12)**, control de acceso **RBAC** (`CLIENTE`, `VETERINARIO`, `ADMIN`), prevención de escalamiento de privilegios y mitigación OWASP / Ley N° 19.628.
3. **Pruebas Unitarias TDD e Integración Real:** 33 pruebas automatizadas (JUnit 5 + Mockito + `@SpringBootTest` + `@AutoConfigureMockMvc` + JaCoCo) probando reglas de negocio, criptografía JWT, filtros reales de seguridad (`401`, `403`, `200`, `409`), contratos OpenAPI y enlaces HATEOAS.
4. **Documentación OpenAPI 3 y HATEOAS:** Especificación `/v3/api-docs`, Swagger UI interactivo con `bearerAuth` y respuestas hipermedia `EntityModel` / `CollectionModel` con enlaces `_links`.

---

## 🔑 Credenciales de Prueba (`DataInitializer`)

| Perfil | Correo | Contraseña | Rol |
| :--- | :--- | :--- | :--- |
| Cliente | `cliente@petsalud.cl` | `Cliente123!` | `CLIENTE` |
| Veterinario | `veterinario@petsalud.cl` | `Vet123!` | `VETERINARIO` |
| Administrador | `admin@petsalud.cl` | `Admin123!` | `ADMIN` |

---

## 🚀 Ejecución y Verificación

```powershell
# Ejecutar suite completa (33 tests TDD + Integración Real + Reporte JaCoCo)
.\mvnw.cmd clean test

# Iniciar servidor en puerto 8080 (base H2 en memoria autónoma)
.\mvnw.cmd spring-boot:run
```

- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI 3 JSON:** `http://localhost:8080/v3/api-docs` ([`openapi-petsalud.json`](./openapi-petsalud.json))
- **Reporte JaCoCo:** `target/site/jacoco/index.html`
- **Consola H2:** `http://localhost:8080/h2-console` (`jdbc:h2:mem:petsalud_db`, usuario `sa`)
