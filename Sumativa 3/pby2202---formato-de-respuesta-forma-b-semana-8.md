# Semana 8

## Desarrollo Backend II (PBY2202)

### Formato de respuesta — Evaluación Sumativa 3

| Campo | Detalle |
| :--- | :--- |
| **Nombre estudiante:** | Víctor José Venegas Lindzay |
| **Asignatura:** | Desarrollo Backend II (PBY2202) |
| **Carrera:** | Ingeniería en Informática |
| **Profesor:** | Jorge Carmona |
| **Fecha:** | 16 de diciembre de 2026 |

---

## 1. Resumen técnico del avance respecto a semanas anteriores

La evolución acumulada de **Clínica Veterinaria PetSalud** integra tres capas progresivas de ingeniería backend:
1. **Seguridad y Gobernanza RBAC (Semanas 4–5 / Sumativa 1):** Se consolidó la autenticación stateless mediante **JWT (`JJWT 0.12.6`, algoritmo HS256)** con tiempo de expiración acotado (`1.800.000 ms` / 30 minutos) y secreto parametrizado por variables de entorno (`${JWT_SECRET}`). Se protegió la privacidad de datos clínicos sensibles (Ley N° 19.628) restringiendo el acceso por roles (`CLIENTE`, `VETERINARIO`, `ADMIN`) y bloqueando escalamientos de privilegios en el auto-registro público.
2. **Ingeniería de Pruebas y Reglas de Negocio (Semana 6 / Sumativa 2 + Retroalimentación):** Aplicando diseño dirigido por reglas de negocio (**TDD**) y evitando pruebas cosméticas, se implementaron invariantes reales en el dominio (máquina de estados y detección de conflicto horario en `Cita`, campos obligatorios y validación de rol en `ExpedienteMedico`, cancelación lógica sin `deleteById`, transacciones `@Transactional` en `Venta` con acumulación de puntos de `Recompensa`), validadas junto a la cadena real de filtros de `SecurityConfig`.
3. **Documentación Contractual OpenAPI 3 e Hipermedia HATEOAS (Semana 8 / Sumativa 3):** Sobre esa base segura y probada, se incorporó `springdoc-openapi-starter-webmvc-ui` (`2.6.0`) y `spring-boot-starter-hateoas`. Todos los recursos principales exponen ahora contratos formales en `/v3/api-docs`, interfaz interactiva **Swagger UI** con autenticación `bearerAuth` y respuestas **HAL+JSON** (`EntityModel` / `CollectionModel`) con enlaces dinámicos `_links` para guiar la navegación entre citas, mascotas, expedientes médicos, ventas, productos y recompensas.

---

## 2. Análisis de la documentación generada (OpenAPI + HATEOAS)

### ¿Qué endpoints se documentaron con más detalle?
Se documentaron íntegramente los **9 controladores REST** (`AuthController`, `CitaController`, `ExpedienteMedicoController`, `MascotaController`, `ProductoController`, `VentaController`, `RecompensaController`, `NotificacionController` y `UsuarioController`) con `@Tag`, `@Operation`, `@Parameter` y `@ApiResponses`, destacando por su complejidad clínica y transaccional:
* **Citas (`/api/citas`, `/api/citas/{id}`, `/api/citas/{id}/estado`, `/api/citas/mascota/{id}`, `/api/citas/veterinario/{id}`, `/api/citas/entre-fechas`):** Documentan explícitamente respuestas `200`, `201 Created`, `400 Bad Request` (estado inválido o usuario sin rol veterinario), `404 Not Found` y `409 Conflict` (doble reserva horaria del veterinario).
* **Expedientes Médicos (`/api/expedientes`, `/api/expedientes/{id}`, `/api/expedientes/mascota/{id}`):** Documentan la restricción de acceso `403 Forbidden` para clientes y los códigos `201` / `400` ante fichas clínicas incompletas.
* **Ventas y Recompensas (`/api/ventas`, `/api/ventas/{id}`, `/api/ventas/usuario/{id}`, `/api/recompensas`):** Especifican la carga de lista de IDs, control atómico de stock (`400`) y enlace automático a los puntos generados en el programa de fidelización.

### ¿Qué dificultades encontraste al integrar HATEOAS y cómo las solucionaste?
1. **Recursión infinita y exposición de campos sensibles en HAL+JSON:** Las relaciones bidireccionales JPA (`Usuario -> Mascota -> Cita`) provocaban ciclos en Jackson al envolver entidades dentro de `EntityModel<T>`. Se resolvió anotando las colecciones inversas con `@JsonIgnore`, `@ToString.Exclude`, `@JsonIgnoreProperties` en relaciones `@ManyToOne`, y protegiendo `Usuario.password` con `@JsonProperty(access = Access.WRITE_ONLY)`.
2. **Construcción segura de enlaces condicionales:** En `CitaModelAssembler` y `NotificacionModelAssembler`, enlaces como `mascota`, `cancelar` o `marcar-leida` dependen de que las relaciones no sean nulas o de que la cita no esté ya en estado `"Cancelada"`. Se encapsuló la lógica en ensambladores dedicados (`RepresentationModelAssembler`) con guardas de nulidad y transición de estado.
3. **Coexistencia de HATEOAS con `GlobalExceptionHandler` y Swagger UI:** Se separó explícitamente el esquema de errores (`ErrorResponse`) de los modelos hipermedia y se configuró `OpenApiConfig` con esquema HTTP `bearerAuth` (`JWT`), permitiendo probar los endpoints protegidos directamente desde Swagger UI sin deshabilitar la seguridad.

### ¿Qué mejoras realizaste para cumplir los estándares del proyecto?
* **Corrección de encoding y desacople de BD:** Se estandarizó `application.properties` a UTF-8 (eliminando el error `MalformedInputException`), se configuró H2 en memoria como base autónoma por defecto y se parametrizaron credenciales y `JWT_SECRET` mediante variables de entorno con expiración de 30 minutos (`1800000 ms`).
* **Completitud de rutas requeridas:** Se agregaron los endpoints faltantes solicitados en la pauta (`GET /api/citas`, `GET /api/expedientes`, `GET /api/mascotas`, `GET /api/recompensas`) devolviendo `CollectionModel<EntityModel<...>>`.
* **Blindaje contra escalamiento de privilegios:** En `POST /api/auth/register` y `POST /api/usuarios/registro` se fuerza el rol `CLIENTE` ignorando roles privilegiados enviados por usuarios anónimos.

---

## 3. Evidencia de ejecución

### A. Capturas de Swagger UI (`/swagger-ui.html`)

![Swagger UI Clínica PetSalud OpenAPI 3 y HATEOAS](img/swagger_ui_sumativa3.png)  
*Figura 1: Interfaz interactiva Swagger UI mostrando la especificación OAS 3.0, botón `Authorize` (JWT Bearer) y endpoints documentados.*

### B. Especificación OpenAPI exportada desde `/v3/api-docs`

La especificación completa exportada en vivo se encuentra en el repositorio bajo [`backendpetsalud/openapi-petsalud.json`](backendpetsalud/openapi-petsalud.json) (74 KB, validada para importación directa en Postman). Extracto verificado:

```json
{
  "openapi": "3.0.1",
  "info": {
    "title": "Clínica PetSalud - API REST Backend (OpenAPI & HATEOAS)",
    "version": "2.0.0"
  },
  "servers": [
    { "url": "http://localhost:8080", "description": "Generated server url" }
  ],
  "security": [{ "bearerAuth": [] }],
  "paths": {
    "/api/citas": {
      "get": { "summary": "Listar todas las citas", "responses": { "200": { "description": "Listado obtenido correctamente" } } },
      "post": { "summary": "Agendar nueva cita veterinaria", "responses": { "201": { "description": "Cita agendada exitosamente con enlaces HATEOAS" }, "409": { "description": "Conflicto de horario: veterinario ocupado" } } }
    },
    "/api/expedientes": {
      "get": { "summary": "Listar todos los expedientes médicos" },
      "post": { "summary": "Crear registro clínico" }
    }
  }
}
```

### C. Evidencia de ejecución REST / Postman y enlaces HATEOAS (`_links`)

![Respuesta HAL+JSON con enlaces HATEOAS en GET /api/citas/1](img/hateoas_cita_sumativa3.png)  
*Figura 2: Respuesta real obtenida en `GET /api/citas/1` con token JWT de veterinario, mostrando `EntityModel<Cita>` y sus enlaces dinámicos `_links`.*

Además, se incluye la colección reproducible [`backendpetsalud/requests.http`](backendpetsalud/requests.http) y se validaron los flujos mediante `SecurityOpenApiHateoasIntegrationTest` contra el contexto completo de Spring Boot.

### D. Ejecución de pruebas automatizadas y análisis crítico de cobertura

![Ejecución de 28 pruebas Maven Surefire sin fallos ni saltos](img/mvn_test_sumativa3.png)  
*Figura 3: Consola Maven ejecutando las 28 pruebas unitarias TDD e integración real (`Failures: 0, Errors: 0, Skipped: 0`).*

![Reporte de Cobertura JaCoCo Sumativa 3](img/jacoco_sumativa3.png)  
*Figura 4: Reporte JaCoCo sobre las 37 clases del proyecto (`72%` instrucciones, `56%` ramas).*

**Matriz de Casos de Prueba (28 pruebas en 8 clases — Paridad exacta con `src/test/java`):**
* **Pruebas Unitarias TDD de Reglas de Negocio (18 tests):**
  * `CitaServiceTest` (6): `CP-CIT-01` agendamiento válido; `CP-CIT-02` rechazo por horario ocupado (`IllegalStateException`); `CP-CIT-03` rechazo si usuario no es `VETERINARIO`; `CP-CIT-04` rechazo de estado inválido (`"Perdida"`); `CP-CIT-05` bloqueo de reactivación desde `"Cancelada"`; `CP-CIT-06` cancelación lógica conservando historial sin `deleteById`.
  * `ExpedienteMedicoServiceTest` (3): `CP-EXP-01` creación válida; `CP-EXP-02` rechazo por campos clínicos incompletos; `CP-EXP-03` rechazo por autor sin rol `VETERINARIO`.
  * `VentaServiceTest` (3): `CP-VEN-01` venta con unidades duplicadas descontando stock exacto y acreditando puntos; `CP-VEN-02` rechazo por carrito vacío; `CP-VEN-03` rechazo por stock insuficiente.
  * `MascotaServiceTest` (2): `CP-MAS-01` registro válido; `CP-MAS-02` rechazo sin nombre/especie.
  * `RecompensaServiceTest` (2): `CP-REC-01` acreditación positiva; `CP-REC-02` rechazo de puntos `<= 0`.
  * `UsuarioServiceTest` (2): `CP-USU-01` cifrado BCrypt y rol `CLIENTE` por defecto; `CP-USU-02` rechazo por email duplicado.
* **Pruebas de Integración Real `@SpringBootTest` + `@AutoConfigureMockMvc` (10 tests):**
  * `BackendpetsaludApplicationTests` (1): carga íntegra del contexto con H2 y `DataInitializer`.
  * `SecurityOpenApiHateoasIntegrationTest` (9): `CP-INT-01` `401 Unauthorized` sin JWT; `CP-INT-02` `403 Forbidden` para `CLIENTE` en `/api/expedientes`, `/api/usuarios` y `/api/ventas`; `CP-INT-03` bloqueo de escalamiento de privilegios en `/api/usuarios/registro`; `CP-INT-04` verificación de `_links` HATEOAS en citas, expedientes, mascotas, ventas y productos; `CP-INT-05` flujo E2E de cita -> conflicto `409` -> cancelación lógica; `CP-INT-06` validación de `/v3/api-docs` y `/swagger-ui/index.html`; `CP-INT-07` login inválido `401` y registro JWT `201`; `CP-INT-08` venta transaccional + rollback de stock + HATEOAS de recompensas/notificaciones; `CP-INT-09` RBAC y validación en expedientes + estado inválido `"Perdida"` (`400`).

#### Limitaciones de la Cobertura (Análisis Crítico)
El reporte JaCoCo registra **72% de cobertura de instrucciones (2.889 de 4.001)** y **56% de cobertura de ramas (83 de 146)** sobre 37 clases:
1. **Por qué no se forzó un 100% artificial:** Se evitó deliberadamente escribir pruebas CRUD triviales ("espejo" sobre getters/setters o delegaciones directas a repositorios), priorizando únicamente las reglas de negocio reales, la cadena completa de filtros de `SecurityConfig` (`98%` cubierto) y los ensambladores HATEOAS (`94%` cubierto).
2. **Brechas pendientes identificadas:** `ProductoServiceImpl` (`3%` en unitarios, ejercitado vía `GET /api/productos`) y `NotificacionServiceImpl` (`11%`, ejercitado parcialmente en `GET /no-leidas`) no cuentan aún con pruebas unitarias o E2E sobre sus operaciones `PUT` y `DELETE`, y las pruebas de integración corren sobre **H2 en modo MySQL** en lugar de un contenedor MySQL productivo real.

---

## 4. Reflexión técnica y preguntas de apoyo

### ¿Cómo aporta OpenAPI junto a HATEOAS a la calidad, mantenibilidad y navegabilidad del backend?
OpenAPI 3 define el **contrato estático** (rutas, parámetros, esquemas de error, seguridad JWT), permitiendo que equipos frontend o consumidores externos generen clientes tipados y prueben el sistema sin leer código Java. HATEOAS complementa ese contrato con **navegabilidad dinámica en tiempo de ejecución** (`_links`): cada recurso indica qué acciones son válidas según su estado actual (por ejemplo, una cita `"Cancelada"` deja de ofrecer los enlaces `cancelar` y `completar`), desacoplando al cliente de URLs hardcodeadas.

### ¿Qué estrategias usarás para mantener actualizada esta documentación en versiones futuras?
1. **Documentación como Código (Doc-as-Code):** Mantener `@Operation` y `@ApiResponses` directamente en los controladores evita que el código y la documentación diverjan.
2. **Puerta de Contrato en CI/Tests:** Conservar pruebas automatizadas (como `CP-INT-06`) que consulten `/v3/api-docs` y validen la presencia de rutas críticas y `_links` en cada `mvn test`.

### Respuestas a las preguntas de apoyo
* **¿Qué entidades necesitaron más trabajo para definir correctamente los enlaces HATEOAS?** `Cita`, `ExpedienteMedico` y `Venta`, porque conectan múltiples agregados (`Mascota`, `Usuario`/veterinario, `Producto`, `Recompensa`) y exigen guardas condicionales según estado (`Agendada` vs `Cancelada`) además de `@JsonIgnoreProperties` para evitar recursión en Jackson.
* **¿Cómo detectaste y corregiste inconsistencias en los contratos?** Al contrastar las rutas solicitadas en el caso (`GET /api/citas`, `GET /api/expedientes`) contra el proyecto base, se detectó que faltaban los endpoints de listado general y que no existía un `GlobalExceptionHandler` para estructurar errores `400`/`404`/`409`. Se añadieron ambos y se validaron contra `/v3/api-docs` y Swagger UI.
* **¿Qué valor agregado entrega esto para los desarrolladores que utilicen el API?** Autodescubrimiento completo: pueden autenticarse con `Authorize` en Swagger UI, exportar `openapi-petsalud.json` directo a Postman y seguir las transiciones de negocio válidas mediante `_links` sin consultar manualmente al equipo backend.

---

## 5. Subida de código a GitHub

* **Repositorio Oficial en GitHub:**  
  `https://github.com/vivenegasl/Desarrollo-Backend-II` *(carpeta `Sumativa 3/backendpetsalud`)*

### Estructura exacta del proyecto en `Sumativa 3/backendpetsalud/`
```text
backendpetsalud/
├── src/
│   ├── main/
│   │   ├── java/com/petsalud/backendpetsalud/
│   │   │   ├── BackendpetsaludApplication.java
│   │   │   ├── config/          (DataInitializer, OpenApiConfig)
│   │   │   ├── controller/      (Auth, Cita, ExpedienteMedico, Mascota, Notificacion, Producto, Recompensa, Usuario, Venta)
│   │   │   ├── dto/             (AuthResponse, ErrorResponse, LoginRequest, RegisterRequest)
│   │   │   ├── entity/          (Cita, ExpedienteMedico, Mascota, Notificacion, Producto, Recompensa, Rol, Usuario, Venta)
│   │   │   ├── exception/       (GlobalExceptionHandler)
│   │   │   ├── hateoas/         (8 *ModelAssembler con EntityModel/CollectionModel)
│   │   │   ├── repository/      (8 repositorios JPA)
│   │   │   ├── security/        (SecurityConfig, UsuarioDetails, UsuarioDetailsService + jwt/)
│   │   │   └── service/         (8 interfaces + 8 implementaciones con reglas de negocio)
│   │   └── resources/
│   │       ├── application.properties
│   │       └── application-mysql.properties
│   └── test/
│       ├── java/com/petsalud/backendpetsalud/
│       │   ├── BackendpetsaludApplicationTests.java
│       │   ├── integration/
│       │   │   └── SecurityOpenApiHateoasIntegrationTest.java
│       │   └── service/
│       │       ├── CitaServiceTest.java
│       │       ├── ExpedienteMedicoServiceTest.java
│       │       ├── MascotaServiceTest.java
│       │       ├── RecompensaServiceTest.java
│       │       ├── UsuarioServiceTest.java
│       │       └── VentaServiceTest.java
│       └── resources/
│           └── application.properties
├── openapi-petsalud.json
├── pom.xml
├── requests.http
├── mvnw / mvnw.cmd
└── README.md
```

---

## 6. Entregables

1. **Diseño y justificación de los endpoints documentados:** Todos los endpoints están anotados con OAS 3.0 (`@Operation`, `@ApiResponses`, `@Tag`) y respaldados por la captura de Swagger UI (Figura 1) y el JSON exportado de `/v3/api-docs`.
2. **Configuración del entorno de desarrollo:** Dependencias `springdoc-openapi-starter-webmvc-ui:2.6.0`, `spring-boot-starter-hateoas`, `spring-boot-starter-validation`, `jjwt:0.12.6`, `h2` y `jacoco-maven-plugin:0.8.12` configuradas en `pom.xml`, junto a la estructura modular estándar Maven (`src/main/java` y `src/test/java`).
3. **Implementación de HATEOAS:** Respuestas `EntityModel<T>` y `CollectionModel<EntityModel<T>>` implementadas en `com.petsalud.backendpetsalud.hateoas`, evidenciadas en `GET /api/citas/1` (Figura 2):
   ```java
   EntityModel<Cita> model = EntityModel.of(cita,
       linkTo(methodOn(CitaController.class).obtenerCitaPorId(cita.getId())).withSelfRel(),
       linkTo(methodOn(CitaController.class).listarTodasLasCitas()).withRel("citas")
   );
   ```
4. **Reflexión técnica sobre calidad, navegabilidad y mantenibilidad:** Desarrollada íntegramente en la Sección 4 con análisis crítico de cobertura y estrategia Doc-as-Code.
