# 🐾 PetSalud Backend - Suite de Pruebas Unitarias y Seguridad

[![Java](https://img.shields.io/badge/Java-17%20%7C%2021-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.6-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![JUnit 5](https://img.shields.io/badge/JUnit-5.10.3-blue.svg)](https://junit.org/junit5/)
[![Mockito](https://img.shields.io/badge/Mockito-5.11.0-yellow.svg)](https://site.mockito.org/)
[![JaCoCo](https://img.shields.io/badge/JaCoCo-0.8.12-red.svg)](https://www.jacoco.org/)
[![Tests](https://img.shields.io/badge/Tests-43%2F43%20Passed-success.svg)]()

> **Evaluación Sumativa 2 - Desarrollo Backend II (PBY2202)**  
> **Tema:** Integrando, Aplicando y Analizando Resultados de Pruebas Unitarias en Microservicios con JUnit, Mockito y JaCoCo  
> **Estudiante:** Víctor Venegas Lindzay  
> **Institución:** Duoc UC ONLINE  

---

## 📋 Descripción del Proyecto

El microservicio **Clínica Veterinaria PetSalud** gestiona los procesos operativos, médicos y comerciales de una red de atención animal:
* **Citas Veterinarias:** Agendamiento automatizado, validación de profesional médico y gestión de estados.
* **Expedientes Médicos:** Fichas clínicas digitales protegidas bajo confidencialidad y accesibles solo por veterinarios autorizados.
* **Mascotas y Propietarios:** Relación dinámica de dueños y pacientes caninos/felinos.
* **Ventas y Control de Stock:** Registro de compras comerciales con cálculo de totales y decremento atómico de existencias.

---

## 🏛️ Arquitectura de Software y Pruebas

```
                  [ Suite de Pruebas Automatizadas (JUnit 5 + Mockito) ]
                                             │
                   ┌─────────────────────────┴─────────────────────────┐
                   ▼                                                   ▼
     [ Pruebas Unitarias Aisladas ]                      [ Pruebas de Integración y Contexto ]
    (Mockito @Mock / @InjectMocks)                       (@SpringBootTest / ContextLoads)
                   │                                                   │
                   ▼                                                   ▼
     [ Capa de Servicios de Dominio ]                   [ Capa de Persistencia y Seguridad ]
     ├─ CitaServiceImpl                                  ├─ H2 Database (En Memoria - Test)
     ├─ ExpedienteMedicoServiceImpl                      ├─ Spring Data JPA Repositories
     ├─ MascotaServiceImpl                               └─ SecurityConfig (RBAC Filters)
     ├─ VentaServiceImpl (@Transactional)
     └─ UsuarioServiceImpl
                   │
                   ▼
     [ JaCoCo Maven Plugin 0.8.12 ] ──► Reporte de Cobertura HTML/XML (target/site/jacoco/)
```

---

## 👥 Matriz de Roles y Control de Acceso (RBAC)

| Endpoint | Método | Roles Autorizados | Descripción Operativa |
| :--- | :---: | :---: | :--- |
| `/api/usuarios/registro` | POST | `permitAll()` | Registro público de clientes. |
| `/api/login` | POST | `permitAll()` | Autenticación básica de credenciales. |
| `/api/productos/**` | GET | `permitAll()` | Consulta pública de catálogo de productos. |
| `/api/expedientes/**` | GET, POST, DELETE | `VETERINARIO`, `ADMIN` | Gestión protegida de historias clínicas y diagnósticos. |
| `/api/citas/**` | GET, POST, PUT, DELETE | `CLIENTE`, `VETERINARIO`, `ADMIN` | Agendamiento y seguimiento de atenciones veterinarias. |
| `/api/mascotas/**` | GET, POST, PUT, DELETE | `CLIENTE`, `VETERINARIO`, `ADMIN` | Consulta y actualización de fichas de pacientes. |
| `/api/ventas/**` | GET, POST | `CLIENTE`, `ADMIN` | Compras y reporte de ventas del sistema. |
| `/api/usuarios/**` | GET, PUT, DELETE | `ADMIN` | Administración y gobernanza de cuentas. |

---

## 🧪 Ejecución de Pruebas y Reportes de Cobertura

### 1. Ejecutar la Suite Completa de Tests
Para correr las 43 pruebas unitarias y verificar el 100% de éxito:
```powershell
.\mvnw.cmd test
```
*En Linux / macOS:*
```bash
./mvnw test
```

### 2. Generar y Visualizar el Reporte JaCoCo
El plugin compila automáticamente las métricas en la fase de prueba. Para inspeccionar el reporte visual interactivo:
1. Navega a `target/site/jacoco/index.html`.
2. Ábrelo en tu navegador web preferido para explorar la cobertura detallada por paquete, clase y línea.

---

## 🛠️ Resumen de Mejoras Aplicadas al Código Base

1. **Corrección de Codificación (UTF-8):** Resolución de fallo `MalformedInputException` causado por bytes Windows-1252 en `application.properties`.
2. **Desacople de Base de Datos:** Configuración de H2 en memoria para pruebas (`application.properties` en `src/test/resources`), permitiendo ejecución autónoma e instantánea.
3. **Atomicidad Transaccional (`@Transactional`):** Aplicada en `VentaServiceImpl.realizarVenta` para revertir decrementos de stock ante cualquier error en la orden de compra.
4. **Validación de Perfil Profesional:** Comprobación estricta de `Rol.VETERINARIO` en el agendamiento de citas y creación de expedientes médicos.
5. **Modernización de Seguridad:** Actualización a `authorizeHttpRequests()` de Spring Security 6 y alineación de rutas con los controladores REST.

---

## 🚀 Inicio del Servidor de Desarrollo
Para arrancar el backend en modo de desarrollo local:
```powershell
.\mvnw.cmd spring-boot:run
```
El servicio estará disponible en `http://localhost:8080`.
