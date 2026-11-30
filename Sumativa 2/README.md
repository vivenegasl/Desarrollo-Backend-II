# Evaluación Sumativa 2 – Semana 6

**Asignatura:** Desarrollo Backend II (PBY2202)  
**Estudiante:** Víctor Venegas Lindzay  
**Caso:** Integrando, Aplicando y Analizando Resultados de Pruebas Unitarias en Microservicios con JUnit – Clínica PetSalud  

---

## 📂 Contenido de la Entrega

- **[`backendpetsalud/`](./backendpetsalud/)**: Microservicio Spring Boot 3.3.6 con el código fuente completo, configuración de seguridad (Spring Security 6), perfiles de prueba H2 en memoria, plugins de reporte JaCoCo y 43 pruebas unitarias exhaustivas con Mockito.
- **[`backendpetsalud.zip`](./backendpetsalud.zip)**: Archivo comprimido limpio del código fuente, excluyendo carpetas de compilación (`target/`) y artefactos de IDE (`.idea/`).
- **[`formato_de_respuesta_semana_6.md`](./formato_de_respuesta_semana_6.md)**: Informe técnico oficial con todas las respuestas, análisis de avance (semanas 4 y 5), resultados de pruebas, matriz de casos de prueba y recomendaciones de mejora.
- **[`pauta_de_evaluaci_n_sumativa_semana_6.md`](./pauta_de_evaluaci_n_sumativa_semana_6.md)**: Pauta oficial de evaluación y rúbrica de la semana 6.

---

## 🚀 Cómo Ejecutar las Pruebas y Generar Cobertura

Accede a la carpeta del proyecto y ejecuta mediante el Maven Wrapper:

```powershell
cd backendpetsalud

# 1. Compilar y ejecutar las 43 pruebas unitarias
.\mvnw.cmd test

# 2. Generar reporte interactivo de cobertura JaCoCo
# El reporte se crea en: backendpetsalud/target/site/jacoco/index.html

# 3. Iniciar el servidor en desarrollo
.\mvnw.cmd spring-boot:run
```

En sistemas Linux o macOS:
```bash
cd backendpetsalud
./mvnw test
./mvnw spring-boot:run
```
