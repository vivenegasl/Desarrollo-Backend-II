# Evaluación Final Transversal (EFT) – Semana 9

**Asignatura:** Desarrollo Backend II (PBY2202)  
**Estudiante / Jefe de Proyecto:** Víctor José Venegas Lindzay  
**Caso:** Clínica Veterinaria PetSalud — Backend REST Seguro, Documentado y Validado

---

## 📂 Contenido de la Entrega

- **[`backendpetsalud/`](./backendpetsalud/)**: Proyecto Spring Boot 3.3.6 consolidado y limpio (sin `target/` ni `.idea/`), con Seguridad JWT + RBAC, Reglas TDD, OpenAPI 3, HATEOAS, 33 pruebas automatizadas y JaCoCo.
- **[`informe_eft_semana_9.md`](./informe_eft_semana_9.md)**: Informe técnico completo (con cronograma, arquitectura de seguridad, mejoras, análisis crítico de cobertura y evidencias visuales).
- **[`img/`](./img/)**: Capturas reales de ejecución (`mvn test`, JaCoCo, Swagger UI, HATEOAS HAL+JSON).
- **[`pby2202---instrucciones-específicas-forma-b.md`](./pby2202---instrucciones-específicas-forma-b.md)** y **[`pby2202---pauta-de-evaluación-eft.md`](./pby2202---pauta-de-evaluación-eft.md)**: Documentos oficiales de la evaluación.

---

## 🚀 Ejecución Rápida

```powershell
cd backendpetsalud
.\mvnw.cmd clean test
.\mvnw.cmd spring-boot:run
```
