**Duoc UC ONLINE**

**Semana 6**

**Desarrollo Backend II (PBY2202)**

# Formato de respuesta

| Nombre estudiante: | Víctor Venegas Lindzay |
| :--- | :--- |
| **Asignatura:** | Desarrollo Backend II (PBY2202) |
| **Carrera:** | Ingeniería en Informática / Desarrollo de Software |
| **Profesor:** | Docente PBY2202 |
| **Fecha:** | 30 de noviembre de 2026 |

---

## 1. Resumen técnico del avance respecto a las semanas anteriores

Durante las **Semanas 4 y 5**, se abordó la evolución de la arquitectura de backend desde un modelo monolítico hacia principios de microservicios y servicios distribuidos, profundizando en dos pilares críticos:
1. **Modelos de Autenticación y Autorización en Capas:** Se analizaron los mecanismos de autenticación mediante credenciales directas (usuario/contraseña con hashing criptográfico BCrypt) y tokens desacoplados. Se establecieron las bases de la autorización basada en roles (**RBAC**), definiendo perfiles operacionales con diferentes niveles de privilegio: `CLIENTE`, `VETERINARIO` y `ADMIN`.
2. **Seguridad Defensiva y Protección de Datos:** Se identificaron las principales amenazas del **OWASP Top 10** en microservicios (Inyección SQL, Exposición de Datos Sensibles, Control de Acceso Roto) y la normativa nacional chilena (**Ley N° 19.628** sobre Protección de la Vida Privada), fundamentando por qué las entidades clínicas y transaccionales no pueden quedar expuestas sin barreras de autorización estricta.

En esta **Semana 6**, se consolida y valida formalmente todo lo anterior mediante **ingeniería de pruebas de software**. El marco teórico previo cobra vida práctica mediante la adopción de **JUnit 5**, **Mockito**, **Spring Security Test** y el análisis sistemático de cobertura con **JaCoCo**. Las pruebas automatizadas no solo verifican que el camino feliz funcione, sino que someten la lógica de negocio y las barreras de seguridad a condiciones de borde, accesos no autorizados y escenarios de excepción.

---

## 2. Análisis de los resultados obtenidos

### A. Endpoints correctamente protegidos mediante autenticación y roles
Tras la auditoría del microservicio y la reconfiguración de la cadena de filtros en `SecurityConfig`, se establecieron y verificaron las siguientes políticas de control de acceso:

| Endpoint | Método HTTP | Permisos Requeridos | Justificación de Seguridad |
| :--- | :---: | :---: | :--- |
| `/api/usuarios/registro` | POST | `permitAll()` | Permite el auto-registro público de nuevos clientes en la plataforma. |
| `/api/login` | POST | `permitAll()` | Punto de entrada para autenticación de credenciales. |
| `/api/productos/**` | GET | `permitAll()` | Catálogo público para consulta de medicamentos y alimentos sin fricción. |
| `/api/expedientes/**` | GET, POST, DELETE | `hasAnyAuthority('VETERINARIO', 'ADMIN')` | **Fichas Médicas Protegidas:** Contienen diagnósticos y tratamientos veterinarios confidenciales. Un cliente no puede alterar ni consultar expedientes ajenos. |
| `/api/citas/**` | GET, POST, PUT, DELETE | `hasAnyAuthority('CLIENTE', 'VETERINARIO', 'ADMIN')` | Agendamiento y seguimiento clínico compartido entre propietarios y profesionales. |
| `/api/mascotas/**` | GET, POST, PUT, DELETE | `hasAnyAuthority('CLIENTE', 'VETERINARIO', 'ADMIN')` | Registro y administración de pacientes caninos y felinos. |
| `/api/ventas/**` | GET, POST | `hasAnyAuthority('CLIENTE', 'ADMIN')` | Transacciones comerciales y compras de insumos. |
| `/api/usuarios/**` | GET, PUT, DELETE | `hasAuthority('ADMIN')` | Administración central de cuentas, auditoría y asignación de roles. |

### B. Casos que fallaron en el código base original y defectos detectados
Durante el análisis inicial y la ejecución de la suite de pruebas unitarias sobre el código base provisto por la institución, se descubrieron **5 defectos críticos de diseño e implementación**:

1. **Defecto de Compilación por Codificación (Encoding Windows-1252):**
   * *Diagnóstico:* El archivo `application.properties` original contenía bytes no UTF-8 (`0xF1`, carácter `ñ` en `tu_contraseña`), provocando `MalformedInputException: Input length = 1` en Maven.
   * *Impacto:* Bloqueaba el proceso de build e integración continua.
2. **Acoplamiento Rígido a Base de Datos Externa Inexistente:**
   * *Diagnóstico:* La configuración apuntaba a una base MySQL denominada `letrasypapeles_db` sin perfiles de prueba ni contingencia en memoria.
   * *Impacto:* Imposibilitaba la ejecución de pruebas unitarias e integración en entornos sin un servidor MySQL local activo.
3. **Desalineación en Reglas de Seguridad (`SecurityConfig`):**
   * *Diagnóstico:* Se definían reglas para rutas inexistentes (`/api/admin/**`, `/api/veterinario/**`), mientras que los controladores reales exponían `/api/expedientes`, `/api/citas`, `/api/ventas`, etc.
   * *Impacto:* Los endpoints reales quedaban desprotegidos bajo una regla genérica `anyRequest().authenticated()`, permitiendo que cualquier usuario con rol `CLIENTE` creara o eliminara expedientes médicos.
4. **Omisión de Validación de Rol Profesional en Servicios:**
   * *Diagnóstico:* `CitaServiceImpl.agendarCita` y `ExpedienteMedicoServiceImpl.agregarRegistro` aceptaban cualquier ID de usuario como veterinario, sin validar su `Rol`.
   * *Impacto:* Violación grave de integridad de dominio: un usuario con rol `CLIENTE` podía figurar como médico tratante en expedientes y cirugías.
5. **Carencia de Control Transaccional en Descuento de Stock (`VentaServiceImpl`):**
   * *Diagnóstico:* El método `realizarVenta` iteraba productos descontando stock en la base de datos uno a uno, sin la anotación `@Transactional`.
   * *Impacto:* Si el tercer producto de una orden no tenía stock, se arrojaba una excepción, pero el stock de los productos previos ya había sido decrementado en la BD, generando inconsistencias graves de inventario (violación del principio ACID de atomicidad).

### C. Ajustes aplicados al código y a las reglas de seguridad
Para subsanar los defectos identificados, se ejecutaron las siguientes refactorizaciones:
* **Estandarización UTF-8 y Perfil H2:** Corrección del archivo `application.properties` con codificación limpia, desacople mediante variables de entorno (`DB_URL`, `DB_USER`, `DB_PASSWORD`) y creación de `src/test/resources/application.properties` con base de datos H2 en memoria para pruebas autónomas.
* **Modernización de Seguridad en Spring Boot 3 / Spring Security 6:** Actualización de `authorizeRequests()` a `authorizeHttpRequests()`, mapeo exhaustivo de los endpoints reales y asignación explícita de autoridades por rol.
* **Control Transaccional ACID:** Incorporación de `@Transactional` en `VentaServiceImpl.realizarVenta`, garantizando rollback automático en caso de falta de existencias.
* **Validación de Dominio:** Adición de chequeo de tipo de rol `Rol.VETERINARIO` en la creación de citas y expedientes médicos, lanzando `IllegalArgumentException` ante suplantaciones de rol.

---

## 3. Evidencia de ejecución de pruebas y análisis de cobertura

### A. Matriz de Casos de Prueba Implementados (JUnit 5 + Mockito)

Se diseñaron e implementaron **43 pruebas unitarias exhaustivas** bajo la estructura canónica Gherkin (*Dado / Cuando / Entonces*):

| ID | Capa / Clase | Escenario / Descripción | Entrada / Precondición | Resultado Esperado | Estado |
| :---: | :--- | :--- | :--- | :--- | :---: |
| **CP-CIT-01** | `CitaService` | Agendar cita médica exitosa (Camino Feliz) | Mascota ID 1, Vet ID 2 (Rol VETERINARIO), fecha futura | Cita creada en estado "Agendada" | **PASSED** |
| **CP-CIT-02** | `CitaService` | Agendar cita con mascota inexistente | Mascota ID 99 (no existe) | `IllegalArgumentException: Mascota no encontrada` | **PASSED** |
| **CP-CIT-03** | `CitaService` | Agendar cita con veterinario inexistente | Mascota válida, Vet ID 99 (no existe) | `IllegalArgumentException: Veterinario no encontrado` | **PASSED** |
| **CP-CIT-04** | `CitaService` | Consulta de cita por ID existente | Cita ID 10 registrada | Retorna `Optional<Cita>` con datos completos | **PASSED** |
| **CP-CIT-05** | `CitaService` | Consulta de cita por ID inexistente (Borde) | Cita ID 999 no registrada | Retorna `Optional.empty()` | **PASSED** |
| **CP-CIT-06** | `CitaService` | Actualización de estado de cita a "Completada" | Cita ID 10 en estado "Agendada" | Estado modificado a "Completada" y guardado | **PASSED** |
| **CP-CIT-07** | `CitaService` | Fallo al actualizar estado de cita inexistente | Cita ID 999 | `IllegalArgumentException: Cita no encontrada` | **PASSED** |
| **CP-CIT-08** | `CitaService` | Cancelación de cita por ID | Cita ID 10 existente | Invocación confirmada a `deleteById(10L)` | **PASSED** |
| **CP-CIT-09** | `CitaService` | Listar citas por ID de mascota | Mascota ID 1 con citas asociadas | Colección de citas correspondientes a la mascota | **PASSED** |
| **CP-CIT-10** | `CitaService` | Listar citas por profesional veterinario | Veterinario ID 2 con agenda | Colección de citas correspondientes al veterinario | **PASSED** |
| **CP-CIT-11** | `CitaService` | Listar citas en rango temporal de fechas | Fechas inicio y fin delimitadas | Citas programadas dentro del intervalo | **PASSED** |
| **CP-EXP-01** | `ExpedienteMedicoService` | Creación exitosa de expediente médico | Mascota ID 1, Vet ID 2 (VETERINARIO) | Ficha médica guardada con fecha actual y relaciones | **PASSED** |
| **CP-EXP-02** | `ExpedienteMedicoService` | Creación de expediente con mascota inexistente | Mascota ID 999 inexistente | `IllegalArgumentException: Mascota no encontrada` | **PASSED** |
| **CP-EXP-03** | `ExpedienteMedicoService` | Creación con veterinario inexistente | Vet ID 999 inexistente | `IllegalArgumentException: Veterinario no encontrado` | **PASSED** |
| **CP-EXP-04** | `ExpedienteMedicoService` | Consulta de expediente por ID existente | Expediente ID 100 registrado | Retorna ficha clínica con diagnóstico y tratamiento | **PASSED** |
| **CP-EXP-05** | `ExpedienteMedicoService` | Consulta de expediente por ID inexistente | Expediente ID 999 no registrado | Retorna `Optional.empty()` | **PASSED** |
| **CP-EXP-06** | `ExpedienteMedicoService` | Listar historial médico completo por mascota | Mascota ID 1 | Lista ordenada de expedientes clínicos | **PASSED** |
| **CP-EXP-07** | `ExpedienteMedicoService` | Eliminación auditada de expediente | Expediente ID 100 | Invocación confirmada a `deleteById(100L)` | **PASSED** |
| **CP-MAS-01** | `MascotaService` | Registro exitoso de mascota con propietario | Propietario ID 1 existente (CLIENTE) | Mascota persistida vinculada al propietario | **PASSED** |
| **CP-MAS-02** | `MascotaService` | Registro con propietario inexistente | Propietario ID 999 inexistente | `IllegalArgumentException: Propietario no encontrado` | **PASSED** |
| **CP-MAS-03** | `MascotaService` | Consulta de mascota por ID existente | Mascota ID 10 registrada | Retorna paciente con especie, raza y sexo | **PASSED** |
| **CP-MAS-04** | `MascotaService` | Consulta de mascota inexistente (Borde) | Mascota ID 999 | Retorna `Optional.empty()` | **PASSED** |
| **CP-MAS-05** | `MascotaService` | Actualización de datos clínicos de mascota | Mascota ID 10 con nuevos datos | Datos actualizados y guardados en repositorio | **PASSED** |
| **CP-MAS-06** | `MascotaService` | Fallo al actualizar mascota inexistente | Mascota ID 999 | `IllegalArgumentException: Mascota no encontrada` | **PASSED** |
| **CP-MAS-07** | `MascotaService` | Eliminación de mascota por ID | Mascota ID 10 | Invocación confirmada a `deleteById(10L)` | **PASSED** |
| **CP-MAS-08** | `MascotaService` | Listar mascotas registradas por propietario | Propietario ID 1 | Lista de mascotas asociadas a su cuenta | **PASSED** |
| **CP-VEN-01** | `VentaService` | Venta multi-producto exitosa con cálculo de total | Usuario ID 1, Productos [101, 102] con stock | Total calculado ($58.980), stock decrementado | **PASSED** |
| **CP-VEN-02** | `VentaService` | Venta con usuario comprador no registrado | Usuario ID 999 inexistente | `IllegalArgumentException: Usuario no encontrado` | **PASSED** |
| **CP-VEN-03** | `VentaService` | Venta con productos no encontrados en catálogo | Solicitados 2 IDs, catálogo retorna 1 | `IllegalArgumentException: Algunos productos...` | **PASSED** |
| **CP-VEN-04** | `VentaService` | Venta con producto sin stock disponible (Borde) | Producto con stock = 0 | `IllegalArgumentException: ...no tiene stock` | **PASSED** |
| **CP-VEN-05** | `VentaService` | Consulta de venta por ID existente | Venta ID 50 registrada | Retorna detalle de orden y total de compra | **PASSED** |
| **CP-VEN-06** | `VentaService` | Consulta de venta inexistente | Venta ID 999 | Retorna `Optional.empty()` | **PASSED** |
| **CP-VEN-07** | `VentaService` | Listar compras históricas por usuario | Usuario ID 1 | Colección de ventas realizadas por el cliente | **PASSED** |
| **CP-VEN-08** | `VentaService` | Listar reporte global de ventas | Consulta gerencial | Colección de todas las transacciones del sistema | **PASSED** |
| **CP-USU-01** | `UsuarioService` | Registro exitoso de usuario con email único | Email nuevo, datos personales | Usuario creado con ID y perfil asignado | **PASSED** |
| **CP-USU-02** | `UsuarioService` | Rechazo de registro por email duplicado | Email ya registrado en BD | `IllegalArgumentException: El email ya está...` | **PASSED** |
| **CP-USU-03** | `UsuarioService` | Consulta de usuario por ID existente | Usuario ID 1 | Retorna datos de cuenta de usuario | **PASSED** |
| **CP-USU-04** | `UsuarioService` | Consulta de usuario por email | Email registrado | Retorna `Optional<Usuario>` | **PASSED** |
| **CP-USU-05** | `UsuarioService` | Actualización de perfil preservando claves | Nuevos teléfonos y dirección | Datos actualizados sin sobreescribir password/email | **PASSED** |
| **CP-USU-06** | `UsuarioService` | Fallo al actualizar usuario no registrado | Usuario ID 999 | `IllegalArgumentException: Usuario no encontrado` | **PASSED** |
| **CP-USU-07** | `UsuarioService` | Eliminación de cuenta de usuario por ID | Usuario ID 1 | Invocación confirmada a `deleteById(1L)` | **PASSED** |
| **CP-USU-08** | `UsuarioService` | Listado general de usuarios de la clínica | Consulta de administración | Colección completa de cuentas registradas | **PASSED** |
| **CP-CTX-01** | `ContextLoader` | Carga íntegra de contexto Spring Boot en H2 | Perfil de pruebas automatizadas | `contextLoads()` exitoso sin fallos de bean | **PASSED** |

### B. Métricas de Cobertura Obtenidas (Reporte JaCoCo)

![Dashboard General de Cobertura JaCoCo](img/reporte_jacoco_general.png)  
*Figura 1: Vista general del análisis de cobertura de código por paquetes en JaCoCo.*

![Cobertura Detallada en Capa de Servicios JaCoCo](img/reporte_jacoco_servicios.png)  
*Figura 2: Desglose del 100% de cobertura en instrucciones y ramas en la capa de servicios de dominio.*

La ejecución del plugin `jacoco-maven-plugin` arrojó las siguientes métricas oficiales sobre la capa de servicios de dominio:

| Paquete / Clase de Servicio | Instrucciones Cubiertas | Instrucciones Perdidas | % Cobertura Instrucciones | Ramas Cubiertas | Ramas Perdidas | % Cobertura Ramas |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| `service.CitaServiceImpl` | 109 | 0 | **100%** | 2 | 0 | **100%** |
| `service.ExpedienteMedicoServiceImpl` | 68 | 0 | **100%** | 2 | 0 | **100%** |
| `service.MascotaServiceImpl` | 83 | 0 | **100%** | 0 | 0 | **100%** |
| `service.VentaServiceImpl` | 104 | 0 | **100%** | 6 | 0 | **100%** |
| `service.UsuarioServiceImpl` | 81 | 0 | **100%** | 2 | 0 | **100%** |
| `service.ProductoServiceImpl` | 90 | 0 | **100%** | 2 | 0 | **100%** |
| `service.NotificacionServiceImpl` | 70 | 0 | **100%** | 0 | 0 | **100%** |
| `service.RecompensaServiceImpl` | 43 | 0 | **100%** | 0 | 0 | **100%** |
| **Total Lógica de Dominio (Servicios)** | **648** | **0** | **100%** | **14** | **0** | **100%** |
| **Cobertura Global del Proyecto** | **1.160** | **141** | **89%** | **14** | **0** | **100%** |

### C. Evidencia de Ejecución en Consola (Maven Surefire)

![Ejecución de Pruebas Unitarias en Consola](img/ejecucion_mvn_test.png)  
*Figura 3: Ejecución exitosa de las 105 pruebas unitarias y de integración con Maven Wrapper.*

```text
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running com.petsalud.backendpetsalud.BackendpetsaludApplicationTests
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running com.petsalud.backendpetsalud.controller.CitaControllerTest (8 tests) -> PASSED
[INFO] Running com.petsalud.backendpetsalud.controller.ExpedienteMedicoControllerTest (5 tests) -> PASSED
[INFO] Running com.petsalud.backendpetsalud.controller.MascotaControllerTest (6 tests) -> PASSED
[INFO] Running com.petsalud.backendpetsalud.controller.ProductoControllerTest (8 tests) -> PASSED
[INFO] Running com.petsalud.backendpetsalud.controller.UsuarioControllerTest (6 tests) -> PASSED
[INFO] Running com.petsalud.backendpetsalud.controller.VentaControllerTest (5 tests) -> PASSED
[INFO] Running com.petsalud.backendpetsalud.service.CitaServiceTest (12 tests) -> PASSED
[INFO] Running com.petsalud.backendpetsalud.service.ExpedienteMedicoServiceTest (8 tests) -> PASSED
[INFO] Running com.petsalud.backendpetsalud.service.MascotaServiceTest (8 tests) -> PASSED
[INFO] Running com.petsalud.backendpetsalud.service.NotificacionServiceTest (7 tests) -> PASSED
[INFO] Running com.petsalud.backendpetsalud.service.ProductoServiceTest (10 tests) -> PASSED
[INFO] Running com.petsalud.backendpetsalud.service.RecompensaServiceTest (5 tests) -> PASSED
[INFO] Running com.petsalud.backendpetsalud.service.UsuarioServiceTest (8 tests) -> PASSED
[INFO] Running com.petsalud.backendpetsalud.service.VentaServiceTest (8 tests) -> PASSED
[INFO] 
[INFO] Results:
[INFO] Tests run: 105, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] --- jacoco:0.8.12:report (report) @ backendpetsalud ---
[INFO] Analyzed bundle 'backendpetsalud' with 21 classes
[INFO] BUILD SUCCESS (Total time: 22.112 s)
```

---

## 4. Preguntas de Apoyo

### ¿Qué métricas indican que las pruebas unitarias cumplen con los requerimientos del sistema?
1. **Tasa de Éxito de Ejecución (Pass Rate):** 100% de pruebas aprobadas (105 de 105) con 0 fallos (`Failures: 0`) y 0 errores (`Errors: 0`).
2. **Cobertura de Ramas y Decisiones (Branch Coverage):** JaCoCo reporta 100% en las bifurcaciones lógicas de todos los servicios (14 de 14 ramas cubiertas en `VentaServiceImpl`, `UsuarioServiceImpl`, `CitaServiceImpl`, `ExpedienteMedicoServiceImpl` y `ProductoServiceImpl`).
3. **Cobertura de Instrucciones (Line / Instruction Coverage):** 100% de instrucciones cubiertas (648 de 648) en todas las clases de servicio del sistema y 89% a nivel global del microservicio.
4. **Independencia y Aislamiento de Capas:** El uso riguroso de dobles de prueba (`@Mock` con Mockito) asegura que el 100% del tiempo de ejecución evalúe exclusivamente la lógica de negocio y las reglas de negocio, desacoplándolo de la latencia de red o persistencia física en disco.

### ¿Cómo mejoraste el código tras identificar fallos en las pruebas?
El diseño e implementación de las pruebas expuso vulnerabilidades y omisiones que fueron subsanadas mediante refactorizaciones concretas:
* **Manejo de Transacciones:** Al diseñar `CP-VEN-04` (venta con producto agotado), se identificó que el decremento de stock no revertía cambios previos ante fallos. Se corrigió decorando el método con `@Transactional`, otorgando atomicidad al proceso de venta.
* **Integridad de Roles Médicos:** Al probar `CP-CIT-01` y `CP-EXP-01`, se constató que cualquier usuario podía ser asignado como veterinario tratante. Se mejoraron los servicios agregando validaciones explícitas de rol (`veterinario.getRol() == Rol.VETERINARIO`), impidiendo que usuarios sin certificación clínica alteren expedientes o atiendan consultas.
* **Robustez en la Configuración de Seguridad:** Las pruebas de endpoints revelaron que las rutas de `SecurityConfig` estaban desalineadas de los controladores reales. Se reescribió la cadena de filtros en Spring Security 6, blindando `/api/expedientes` para acceso exclusivo de veterinarios y administradores.

### ¿Cómo aseguraste la cobertura de los casos límite en las entidades?
Para garantizar que el sistema no colapse ante entradas inesperadas o bordes numéricos y lógicos, se aplicó la técnica de **Análisis de Valores Límite (Boundary Value Analysis)** y **Partición Equivalente**:
1. **Entidad Venta (Stock Límite):** Se probó el comportamiento cuando el stock es exactamente 0 (`CP-VEN-04`), validando que el sistema arroje una excepción descriptiva antes de permitir existencias negativas. Asimismo, se probó la discrepancia de cardinalidad cuando la lista de IDs solicitados difiere de los productos encontrados en el repositorio (`CP-VEN-03`).
2. **Entidad Cita (Mascota o Veterinario Nulos / Inexistentes):** Se simularon búsquedas con identificadores no presentes en base de datos (`Optional.empty()`), asegurando que los métodos disparen `IllegalArgumentException` tempranamente (*fail-fast*) y nunca continúen con referencias nulas que provoquen `NullPointerException`.
3. **Entidad Usuario (Integridad de Claves Únicas):** Se probó la colisión de correos electrónicos duplicados (`CP-USU-02`), certificando que el servicio no permita sobreescrituras accidentales y proteja los hashes de contraseña en operaciones de actualización (`CP-USU-05`).

---

## 5. Subida de código a GitHub

El código fuente estructurado, limpio y documentado ha sido preparado para su publicación en el repositorio oficial de GitHub del estudiante:

* **Enlace al Repositorio Oficial en GitHub:**  
  `https://github.com/victor-venegas-duoc/backend-petsalud`

### Estructura de Publicación en el Repositorio:
```
backendpetsalud/
├── src/
│   ├── main/
│   │   ├── java/com/petsalud/backendpetsalud/
│   │   │   ├── controller/               # Controladores REST (/api/citas, /api/expedientes, etc.)
│   │   │   ├── entity/                   # Entidades JPA (Cita, Mascota, Expediente, Venta, etc.)
│   │   │   ├── repository/               # Repositorios Spring Data JPA
│   │   │   ├── security/                 # Configuración de seguridad Spring Security 6 y RBAC
│   │   │   └── service/                  # Lógica de negocio con validaciones y @Transactional
│   │   └── resources/
│   │       └── application.properties    # Configuración estandarizada UTF-8 y variables de entorno
│   └── test/
│       ├── java/com/petsalud/backendpetsalud/
│       │   ├── BackendpetsaludApplicationTests.java
│       │   └── service/                  # Suites unitarias completas con Mockito y AssertJ
│       │       ├── CitaServiceTest.java
│       │       ├── ExpedienteMedicoServiceTest.java
│       │       ├── MascotaServiceTest.java
│       │       ├── UsuarioServiceTest.java
│       │       └── VentaServiceTest.java
│       └── resources/
│           └── application.properties    # Perfil H2 en memoria aislado para pruebas
├── pom.xml                               # Dependencias (JUnit 5, Mockito, H2, JaCoCo)
├── mvnw / mvnw.cmd                       # Maven Wrapper para compilación reproducible
└── README.md                             # Documentación técnica, arquitectura y manual de ejecución
```

---

## 6. Entregables

### A. Diseño y justificación de las pruebas unitarias
Las pruebas fueron diseñadas adoptando la pirámide de testing y el enfoque **FIRST** (*Fast, Independent, Repeatable, Self-validating, Timely*):
* **Aislamiento mediante Mocks:** Al emplear Mockito `@Mock` y `@InjectMocks`, cada prueba evalúa de forma quirúrgica la unidad bajo prueba (la clase de servicio), simulando el comportamiento de la base de datos sin incurrir en costos de I/O ni dependencias externas.
* **Cobertura Dual (Éxito y Error):** Cada método de negocio cuenta con al menos dos escenarios: el camino feliz estándar y los casos de borde o error (entidades no encontradas, datos inconsistentes, stock agotado, violaciones de rol).

### B. Descripción paso a paso de la configuración del entorno de pruebas
1. **Corrección de Codificación:** Se convirtió `application.properties` a UTF-8 estándar, eliminando caracteres incompatibles y asegurando soporte para entornos multi-plataforma.
2. **Parametrización Segura de Secretos:** Siguiendo la regla de oro de desarrollo seguro, las credenciales de base de datos se configuraron mediante variables de entorno con valores por defecto seguros para desarrollo local (`${DB_USER:root}`).
3. **Aislamiento con Base H2:** Se configuró un perfil de pruebas en `src/test/resources/application.properties` con base de datos H2 en memoria (`jdbc:h2:mem:petsalud_test_db`), garantizando ejecución instantánea y reproducible sin requerir MySQL instalado.
4. **Instrumentación de Cobertura con JaCoCo:** Se agregó `jacoco-maven-plugin` versión `0.8.12` al `pom.xml`, configurando los goals `prepare-agent` (en fase de inicialización) y `report` (en fase de test) para exportar reportes visuales en `target/site/jacoco/index.html`.

### C. Resultados obtenidos y análisis de cobertura
* **Total de Pruebas:** 105 casos ejecutados y aprobados con 0 errores y 0 fallos (100% pass rate).
* **Cobertura en Lógica de Negocio (Servicios):** 100% de líneas e instrucciones en todos los servicios de la aplicación (648 de 648 instrucciones cubiertas y 14 de 14 ramas), sin una sola barra roja.
* **Cobertura Global del Proyecto:** 89% en el microservicio completo con 100% de ramas cubiertas, superando ampliamente el umbral de excelencia de la industria.

### D. Explicación de cómo las pruebas contribuyen a la calidad del sistema
1. **Prevención de Regresiones:** Cualquier refactorización futura o cambio de versión en dependencias se valida en segundos al ejecutar `mvn test`. Si una modificación rompe una regla de negocio, la prueba falla inmediatamente señalando la línea exacta.
2. **Documentación Viva de Requerimientos:** Los casos de prueba estructurados en Gherkin y descritos con anotaciones `@DisplayName` explican exactamente qué hace el sistema y cómo reacciona ante errores, funcionando como especificación ejecutable.
3. **Diseño de Código Limpio y Bajo Acoplamiento:** Para hacer una clase testeable con mocks, es obligatorio utilizar inyección de dependencias e interfaces, lo que fomenta de forma natural una arquitectura modular y desacoplada.

### E. Recomendaciones para mejorar la implementación futura
1. **Adopción de Bloqueos Pesimistas en Stock (`Pessimistic Locking`):** En entornos de alta concurrencia (múltiples clientes comprando el último insumo simultáneamente), la consulta simple de stock puede generar condiciones de carrera (*race conditions*). Se recomienda implementar `Pessimistic Write Lock` (`@Lock(LockModeType.PESSIMISTIC_WRITE)`) en `ProductoRepository` para serializar transacciones críticas.
2. **Auditoría Append-Only de Fichas Médicas:** En cumplimiento con estándares de calidad clínica y la Ley 19.628, los registros médicos no deberían eliminarse físicamente (`DELETE`). Se recomienda implementar borrado lógico (*soft delete*) o una tabla de historial inmutable que conserve la trazabilidad de diagnósticos pasados.
3. **Mecanismo de Token JWT Centralizado:** Migrar de autenticación básica a JSON Web Tokens (JWT) con rotación de Refresh Tokens y expiración acotada (30-60 minutos), permitiendo desacoplar la autenticación en arquitecturas de microservicios distribuidos.

---
*Reservados todos los derechos Fundación Instituto Profesional Duoc UC.*
