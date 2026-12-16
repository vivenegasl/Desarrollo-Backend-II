# Desarrollo Backend II (PBY2202)

**Estudiante:** Víctor José Venegas Lindzay  
**Institución:** Duoc UC — Escuela de Informática y Telecomunicaciones  
**Asignatura:** Desarrollo Backend II (PBY2202)  
**Caso:** Clínica Veterinaria PetSalud

---

## 📚 Estructura de Evaluaciones

Este repositorio contiene las soluciones, código fuente y documentación técnica de las evaluaciones de la asignatura **Desarrollo Backend II**:

| Carpeta | Evaluación | Descripción | Tecnologías | Estado |
| :--- | :--- | :--- | :--- | :---: |
| [`sumativa 1/`](./sumativa%201/) | **Evaluación Sumativa 1 (Semana 3)** | Integrando seguridad en aplicaciones Backend: autenticación stateless, RBAC, mitigación OWASP y Ley 19.628 | Spring Boot 3.3.6, Spring Security 6, JJWT 0.12.6, BCrypt, H2/MySQL | ✅ Completado |
| [`Sumativa 2/`](./Sumativa%202/) | **Evaluación Sumativa 2 (Semana 6)** | Integrando, aplicando y analizando pruebas unitarias con JUnit, Mockito y reportes JaCoCo | JUnit 5, Mockito, AssertJ, JaCoCo 0.8.12, H2 | ✅ Completado |
| [`Sumativa 3/`](./Sumativa%203/) | **Evaluación Sumativa 3 (Semana 8)** | Documentación avanzada con OpenAPI 3 (Swagger UI, `/v3/api-docs`) y navegación hipermedia HATEOAS | Springdoc OpenAPI 2.6.0, Spring HATEOAS, JWT, TDD (28 tests) | ✅ Completado |
| [`EFT/`](./EFT/) | **Evaluación Final Transversal (Semana 9)** | Solución backend integral: microservicios, seguridad JWT/RBAC, reglas de negocio TDD, JaCoCo, OpenAPI 3 y HATEOAS | Spring Boot 3.3.6, JWT 0.12.6, TDD + MockMvc (36 tests), JaCoCo, OpenAPI, HATEOAS | ✅ Completado |

---

## 🚀 Ejecución Rápida del Proyecto Final (`EFT/backendpetsalud`)

Cada carpeta es autocontenida y puede ejecutarse de forma independiente sin requerir una base MySQL externa (utiliza **H2 en memoria** por defecto y carga datos semilla mediante `DataInitializer`):

```powershell
cd EFT/backendpetsalud

# Ejecutar suite completa de pruebas TDD e integración real + reporte JaCoCo
.\mvnw.cmd clean test

# Iniciar servidor backend en http://localhost:8080
.\mvnw.cmd spring-boot:run
```

En Linux / macOS:
```bash
cd EFT/backendpetsalud
./mvnw clean test
./mvnw spring-boot:run
```

### Endpoints de Documentación y Consola Local
* **Swagger UI:** `http://localhost:8080/swagger-ui.html`
* **Especificación OpenAPI 3 (JSON):** `http://localhost:8080/v3/api-docs`
* **Consola H2:** `http://localhost:8080/h2-console` *(JDBC URL: `jdbc:h2:mem:petsalud_db` | User: `sa` | Sin contraseña)*

---

## 🛠️ Tecnologías Generales

* **Lenguaje:** Java 17 / 21
* **Framework:** Spring Boot 3.3.6 (Web, Data JPA, Validation, HATEOAS)
* **Seguridad:** Spring Security 6, JJWT 0.12.6 (HS256), BCrypt, RBAC (`CLIENTE`, `VETERINARIO`, `ADMIN`)
* **Testing & Calidad:** JUnit 5, Mockito, AssertJ, Spring Security Test / MockMvc, JaCoCo 0.8.12
* **Documentación API:** Springdoc OpenAPI 3 (`2.6.0`) / Swagger UI, Spring HATEOAS (`EntityModel` / `CollectionModel`)
* **Build & Persistencia:** Maven Wrapper (`mvnw` / `mvnw.cmd`), H2 Database (dev/test) & MySQL (perfil productivo)
