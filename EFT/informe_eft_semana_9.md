# Semana 9 — Evaluación Final Transversal (EFT)

## Desarrollo Backend II (PBY2202) — Clínica Veterinaria PetSalud

| Campo | Detalle |
| :--- | :--- |
| **Nombre estudiante:** | Víctor José Venegas Lindzay |
| **Asignatura:** | Desarrollo Backend II (PBY2202) |
| **Carrera:** | Ingeniería en Informática |
| **Docente:** | Jorge Carmona |
| **Modalidad / Rol:** | Individual — Jefe de Proyecto y Desarrollador Backend Integral |
| **Fecha:** | 16 de diciembre de 2026 |

---

## 1. Gestión del Proyecto y Cronograma de Desarrollo

Conforme a las instrucciones de la Evaluación Final Transversal, al desarrollar el proyecto de forma individual asumí el liderazgo técnico (**Jefe de Proyecto**) y la ejecución completa de los hitos bajo el siguiente cronograma:

| Fase | Hito / Actividad | Responsable | Entregable Verificado | Estado |
| :---: | :--- | :--- | :--- | :---: |
| **1** | Auditoría del proyecto base y corrección de infraestructura | Víctor Venegas | UTF-8, H2 en memoria, variables de entorno (`pom.xml`, `application.properties`) | **Completado** |
| **2** | Seguridad Stateless con Spring Security 6, JWT y RBAC | Víctor Venegas | `JwtTokenProvider`, filtros, `AuthController`, prevención escalamiento | **Completado** |
| **3** | Implementación de reglas de negocio reales (TDD) | Víctor Venegas | Conflicto horario, máquina de estados, cancelación lógica, ventas `@Transactional` | **Completado** |
| **4** | Documentación OpenAPI 3 y Navegabilidad HATEOAS | Víctor Venegas | `OpenApiConfig`, `@Operation`/`@ApiResponses`, 8 `*ModelAssembler`, Swagger UI | **Completado** |
| **5** | Suite de 36 pruebas TDD e integración real + JaCoCo | Víctor Venegas | 10 clases de prueba (`Failures: 0, Skipped: 0`), reporte `jacoco.csv` | **Completado** |
| **6** | Informe técnico, repositorio GitHub y presentación Kaltura | Víctor Venegas | `PBY2202_EFT_S9_Víctor_Lindzay.docx`, GitHub y guion de video (7–10 min) | **Completado** |

---

## 2. Arquitectura Integrada y Operaciones de Microservicios

El backend unifica la gestión operativa de **Clínica PetSalud** en **Spring Boot 3.3.6** (Java 17/21) sobre una arquitectura modular en capas:
* **Módulo de Autenticación (`AuthController`):** Login con emisión de JWT Bearer y registro público seguro (`Rol.CLIENTE`).
* **Módulo Clínico (`CitaController`, `ExpedienteMedicoController`, `MascotaController`):** Agendamiento con control de disponibilidad horaria del veterinario, gestión de estados (`Agendada`, `Completada`, `Cancelada`) y fichas médicas digitales confidenciales.
* **Módulo Comercial y Fidelización (`ProductoController`, `VentaController`, `RecompensaController`):** Catálogo público, alertas de stock bajo, ventas atómicas `@Transactional` y acumulación automática de puntos (1 punto cada $1.000).
* **Módulo de Comunicación y Gobernanza (`NotificacionController`, `UsuarioController`):** Recordatorios para clientes y administración de cuentas por `ADMIN`.

---

## 3. Configuración de Frameworks de Seguridad y Protección de Datos

### A. Arquitectura Spring Security 6 + JWT (`JJWT 0.12.6`)
1. **Autenticación Stateless HS256:** `JwtTokenProvider` firma tokens con `HMAC-SHA256`, secreto inyectado vía variable de entorno (`${JWT_SECRET}`) y vigencia acotada a **30 minutos (`1.800.000 ms` vía `${JWT_EXPIRATION}`)**, cumpliendo cero secretos expuestos en el código fuente.
2. **Cifrado y Privacidad (Ley N° 19.628 / OWASP A02):**
   * Contraseñas cifradas con **`BCryptPasswordEncoder(12)`** (factor de costo 12).
   * Campo `Usuario.password` anotado con `@JsonProperty(access = Access.WRITE_ONLY)` y `@ToString.Exclude` para impedir cualquier filtración en respuestas JSON o logs.
3. **Defensa contra Amenazas OWASP:**
   * **SQL Injection (A03):** Todas las consultas utilizan Spring Data JPA con parámetros vinculados (`PreparedStatements`).
   * **Broken Access Control (A01):** Cadena declarativa en `SecurityConfig` + bloqueo de auto-asignación de roles en `/api/auth/register` y `/api/usuarios/registro` (siempre asigna `Rol.CLIENTE`).
   * **Manejadores Controlados:** `JwtAuthenticationEntryPoint` (`401 Unauthorized`) y `CustomAccessDeniedHandler` (`403 Forbidden`) retornan `ErrorResponse` JSON sin exponer stacktraces.

### B. Matriz de Control de Acceso Basado en Roles (RBAC)

| Endpoint | Métodos | Roles Autorizados | Criterio de Seguridad / Normativa |
| :--- | :---: | :---: | :--- |
| `/api/auth/**`, `/api/usuarios/registro` | POST | `permitAll()` | Login JWT y registro público restringido a `CLIENTE`. |
| `/api/productos/**` | GET | `permitAll()` | Catálogo público de tienda veterinaria. |
| `/swagger-ui/**`, `/v3/api-docs/**` | GET | `permitAll()` | Documentación OpenAPI 3 interactiva. |
| `/api/expedientes/**` | GET, POST | `VETERINARIO`, `ADMIN` | Confidencialidad médica (Ley 19.628); prohibido para clientes (`403`). |
| `/api/expedientes/{id}` | DELETE | `ADMIN` | Eliminación restringida exclusivamente a administración. |
| `/api/citas/{id}/estado`, `/veterinario/**` | PUT, GET | `VETERINARIO`, `ADMIN` | Seguimiento médico y gestión de agenda clínica. |
| `/api/citas/**`, `/api/mascotas/**`, `/api/notificaciones/**` | GET, POST, PUT, DELETE | `CLIENTE`, `VETERINARIO`, `ADMIN` | Gestión operativa de dueños y atención veterinaria. |
| `/api/ventas` (global) | GET | `ADMIN` | Reporte financiero consolidado de la clínica. |
| `/api/usuarios/**` | GET, PUT, DELETE | `ADMIN` | Gobernanza y auditoría de cuentas de usuario. |

---

## 4. Mejoras Aplicadas al Sistema Durante el Desarrollo

Al someter el código base provisto a pruebas dirigidas por reglas de negocio (**TDD**) y auditoría de seguridad, se identificaron y corrigieron **6 defectos estructurales**:

| N° | Defecto en el Código Base Original | Mejora Implementada | Evidencia en Código |
| :-: | :--- | :--- | :--- |
| **1** | Error de compilación `MalformedInputException` por encoding Windows-1252 (`ñ`) y dependencia rígida a MySQL `letrasypapeles_db`. | Estandarización UTF-8, variables de entorno (`DB_URL`, `JWT_SECRET`) y H2 autónoma por defecto. | `application.properties`, `pom.xml` |
| **2** | `SecurityConfig` obsoleto con rutas inexistentes (`/api/admin/**`) sin JWT ni filtro RBAC real. | Migración a `authorizeHttpRequests()`, JWT HS256, `401/403` JSON y anti-escalamiento en registro. | `SecurityConfig.java`, `AuthController.java`, `security/jwt/` |
| **3** | `CitaServiceImpl` permitía doble reserva horaria, estados inválidos y borraba historial con `deleteById`. | Validación de conflicto horario (`409`), máquina de estados (`Agendada`, `Completada`, `Cancelada`) y cancelación lógica sin `deleteById`. | `CitaServiceImpl.java`, `CitaRepository.java` |
| **4** | `ExpedienteMedicoServiceImpl` aceptaba fichas clínicas vacías y usuarios no veterinarios. | Validación obligatoria de `descripcion`, `diagnostico`, `tratamiento` y `Rol.VETERINARIO`. | `ExpedienteMedicoServiceImpl.java` |
| **5** | `VentaServiceImpl` descontaba stock sin `@Transactional` y no validaba cantidades repetidas ni otorgaba recompensas. | Transaccionalidad ACID (`@Transactional`), conteo real por producto e integración automática con `RecompensaRepository`. | `VentaServiceImpl.java` |
| **6** | Ausencia de manejo estructurado de errores, recursión JSON bidireccional, falta de OpenAPI y HATEOAS. | `GlobalExceptionHandler` (`400`/`404`/`409`), `@JsonIgnore`/`@JsonIgnoreProperties`, `OpenApiConfig` y 8 `*ModelAssembler`. | `GlobalExceptionHandler.java`, `hateoas/*`, `controller/*` |

---

## 5. Pruebas Unitarias TDD, Integración Real y Análisis de Cobertura

Siguiendo un enfoque de calidad basado en invariantes reales (evitando pruebas cosméticas o `MockMvcBuilders.standaloneSetup` para validar seguridad), se implementaron **36 pruebas automatizadas en 10 clases**, logrando **0 fallos, 0 errores y 0 pruebas saltadas (`Skipped: 0`)**.

![Consola Maven Surefire 36 de 36 pruebas aprobadas](img/mvn_test_eft.png)  
*Figura 1: Ejecución completa de `.\mvnw.cmd clean test` (36 pruebas aprobadas, 0 fallos, 0 saltadas).*

![Reporte de Cobertura JaCoCo EFT](img/jacoco_eft.png)  
*Figura 2: Resumen de cobertura JaCoCo por paquete sobre las 37 clases del proyecto.*

### A. Resumen de Casos de Prueba Implementados (36 Pruebas)

* **Pruebas Unitarias TDD de Reglas de Negocio (21 tests en servicios):**
  * `CitaServiceTest` (6): Agendamiento válido (`CP-CIT-01`), rechazo por horario ocupado (`CP-CIT-02`), rechazo sin rol `VETERINARIO` (`CP-CIT-03`), rechazo de estado `"Perdida"` (`CP-CIT-04`), bloqueo de reactivación desde `"Cancelada"` (`CP-CIT-05`), cancelación lógica sin `deleteById` (`CP-CIT-06`).
  * `ExpedienteMedicoServiceTest` (3): Creación completa (`CP-EXP-01`), rechazo de ficha incompleta (`CP-EXP-02`), rechazo de autor no veterinario (`CP-EXP-03`).
  * `VentaServiceTest` (3): Descuento exacto en unidades repetidas + puntos de fidelización (`CP-VEN-01`), carrito vacío (`CP-VEN-02`), stock insuficiente (`CP-VEN-03`).
  * `ProductoServiceTest` (3): Nombre duplicado (`CP-PROD-01`), alerta de stock bajo (`CP-PROD-02`), producto inexistente (`CP-PROD-03`).
  * `MascotaServiceTest` (2): Registro vinculado (`CP-MAS-01`), campos obligatorios faltantes (`CP-MAS-02`).
  * `RecompensaServiceTest` (2): Acreditación positiva (`CP-REC-01`), rechazo de puntos `<= 0` (`CP-REC-02`).
  * `UsuarioServiceTest` (2): Cifrado BCrypt + rol `CLIENTE` (`CP-USU-01`), email duplicado (`CP-USU-02`).
* **Pruebas Criptográficas JWT (`JwtTokenProviderTest` — 3 tests):**
  * `CP-JWT-01` extracción de claims y expiración 30 min; `CP-JWT-02` rechazo de firma alterada; `CP-JWT-03` rechazo de token malformado, vacío y expirado.
* **Pruebas de Integración Real `@SpringBootTest` + `@AutoConfigureMockMvc` (12 tests = 1 contexto + 11 E2E):**
  * `BackendpetsaludApplicationTests` (1): Arranque completo con H2 y `DataInitializer`.
  * `SecurityOpenApiHateoasIntegrationTest` (11): `CP-INT-01` `401` sin JWT; `CP-INT-02` `403` de `CLIENTE` en expedientes/usuarios/ventas; `CP-INT-03` bloqueo de escalamiento de privilegios en `/api/usuarios/registro`; `CP-INT-04` enlaces `_links` HATEOAS en citas/expedientes/mascotas/ventas/productos; `CP-INT-05` flujo E2E cita -> conflicto `409` -> cancelación lógica; `CP-INT-06` `/v3/api-docs` y `/swagger-ui/index.html`; `CP-INT-07` login inválido `401` y `/api/auth/register` JWT; `CP-INT-08` venta transaccional + rollback stock + HATEOAS de recompensas/notificaciones; `CP-INT-09` expedientes RBAC (`403`/`400`/`201`) + estado inválido `"Perdida"` (`400`); `CP-INT-10` RBAC inventario (`403`/`201`) + alerta stock bajo; `CP-INT-11` rechazo `401` ante JWT manipulado + ciclo completo de notificación HATEOAS.

### B. Análisis Crítico y Limitaciones de la Cobertura

El reporte JaCoCo registra **77% de cobertura global de instrucciones (3.101 de 4.001)** y **60% de cobertura de ramas (88 de 146)**, destacando **98%** en `security`, **94%** en `security.jwt`, **94%** en `hateoas` y **99%** en `config`.

**Limitaciones identificadas (análisis objetivo):**
1. **Cobertura estructural vs. cobertura de negocio:** El 60% de ramas refleja 146 bifurcaciones reales añadidas por las reglas nuevas; las ramas no cubiertas corresponden mayormente a métodos administrativos `PUT`/`DELETE` simples (`eliminarUsuario`, `eliminarMascota`, `actualizarUsuario`) que no se inflaron con pruebas espejo triviales.
2. **Aislamiento de Mocks vs. Persistencia Productiva:** Las pruebas unitarias de servicio usan Mockito (por lo que no prueban SQL real), mientras que las 12 pruebas de integración corren sobre **H2 en modo MySQL**; en un entorno productivo multi-instancia se requeriría validar bloqueos pesimistas de concurrencia (`SELECT ... FOR UPDATE`) directamente contra MySQL mediante Testcontainers.

---

## 6. Documentación OpenAPI 3 y HATEOAS

Se integró `springdoc-openapi-starter-webmvc-ui:2.6.0` junto a `spring-boot-starter-hateoas`. Todos los endpoints están documentados con `@Tag`, `@Operation`, `@Parameter` y `@ApiResponses`, y el esquema global `bearerAuth` permite autenticarse directamente desde Swagger UI.

![Swagger UI Clínica PetSalud OpenAPI 3](img/swagger_ui_eft.png)  
*Figura 3: Interfaz Swagger UI en `http://localhost:8080/swagger-ui.html` con especificación OAS 3.0 y seguridad `bearerAuth`.*

![Respuesta HAL+JSON HATEOAS de Cita](img/hateoas_cita_eft.png)  
*Figura 4: Respuesta real `200 OK` (`application/hal+json`) de `GET /api/citas/1` exponiendo enlaces dinámicos `_links`.*

---

## 7. Estructura del Repositorio en GitHub y Presentación Video

* **Repositorio Oficial:** `https://github.com/vivenegasl/Desarrollo-Backend-II` *(carpeta `EFT/backendpetsalud`)*
* **Video Explicativo Kaltura (7–10 min):** Presentación de arquitectura, ejecución en vivo de pruebas, validación JWT/RBAC y demostración interactiva en Swagger UI/HATEOAS (entregado mediante Kaltura en el AVA).

```text
EFT/backendpetsalud/
├── src/
│   ├── main/java/com/petsalud/backendpetsalud/
│   │   ├── BackendpetsaludApplication.java
│   │   ├── config/          (DataInitializer, OpenApiConfig)
│   │   ├── controller/      (9 controladores REST con @Operation y HATEOAS)
│   │   ├── dto/             (AuthResponse, ErrorResponse, LoginRequest, RegisterRequest)
│   │   ├── entity/          (9 entidades JPA con protección JSON)
│   │   ├── exception/       (GlobalExceptionHandler)
│   │   ├── hateoas/         (8 *ModelAssembler con EntityModel/CollectionModel)
│   │   ├── repository/      (8 repositorios JPA)
│   │   ├── security/        (SecurityConfig, UsuarioDetails, UsuarioDetailsService + jwt/)
│   │   └── service/         (8 interfaces + 8 implementaciones con reglas TDD)
│   ├── main/resources/      (application.properties, application-mysql.properties)
│   └── test/java/com/petsalud/backendpetsalud/
│       ├── BackendpetsaludApplicationTests.java
│       ├── integration/     (SecurityOpenApiHateoasIntegrationTest - 11 tests)
│       ├── security/        (JwtTokenProviderTest - 3 tests)
│       └── service/         (Cita, ExpedienteMedico, Mascota, Producto, Recompensa, Usuario, Venta - 21 tests)
├── openapi-petsalud.json
├── pom.xml
├── requests.http
├── mvnw / mvnw.cmd
└── README.md
```

---

## 8. Conclusiones

La consolidación final de **Clínica Veterinaria PetSalud** demuestra que la calidad en microservicios backend depende de la integración disciplinada de tres pilares:
1. **Seguridad por diseño:** La combinación de Spring Security 6 stateless, JWT HS256 con expiración de 30 minutos, variables de entorno y prevención de escalamiento de privilegios resguarda la información sensible exigida por la Ley N° 19.628.
2. **Pruebas guiadas por el dominio (TDD):** Validar reglas reales (conflictos horarios, máquina de estados, cancelación sin destrucción de historial y transacciones ACID) protege el negocio mucho mejor que perseguir porcentajes artificiales sobre código trivial.
3. **Contratos claros y navegabilidad:** OpenAPI 3 junto a HATEOAS transforman los microservicios en una API autodescubrible, verificable desde Swagger UI o Postman y preparada para evolucionar sin romper integraciones.
