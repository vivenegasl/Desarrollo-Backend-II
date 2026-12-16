# Semana 9

## Desarrollo Backend II (PBY2202)

### Instrucciones específicas

---

## Descripción de la actividad

Durante esta novena semana se llevará a cabo la Evaluación Final Transversal (EFT) de la asignatura, la cual consiste en el desarrollo de una aplicación backend grupal (2 a 3 integrantes), en la que deberás aplicar los conocimientos adquiridos a través de un caso planteado.

La actividad se compone de dos partes: en la primera, deberás implementar una solución técnica que integre microservicios, frameworks de seguridad, pruebas unitarias y documentación bajo estándares como OpenAPI Specification (OAS) y HATEOAS, evidenciando configuraciones, resultados y mejoras aplicadas; en la segunda, deberás presentar el funcionamiento de tu solución mediante un video, explicando detalladamente cada uno de los procesos desarrollados, con énfasis en su ejecución, funcionalidad y las conclusiones alcanzadas a lo largo de la experiencia de aprendizaje.

---

## Instrucciones específicas

Previo al desarrollo de esta actividad, dentro del grupo deberán definir un jefe de proyecto para cada paso a realizar y utilizar un cronograma para ir registrando el desarrollo de las actividades.

Considerando un contexto, deberán desarrollar el backend de esta aplicación, enfocándose en:

* Implementar los microservicios necesarios para manejar las operaciones descritas.
* Aplicar frameworks de seguridad para proteger los datos y operaciones críticas.
* Crear pruebas unitarias para asegurar la calidad y funcionalidad de los componentes desarrollados.
* Documentar los microservicios utilizando estándares como OpenAPI Specification (OAS) y HATEOAS.

---

## Contexto: Clínica veterinaria “PETSALUD”

La industria veterinaria en Chile ha jugado un papel clave en el cuidado y bienestar de las mascotas desde mediados del siglo XX. Con el crecimiento de la población de mascotas y una mayor conciencia sobre su cuidado, la demanda de servicios veterinarios de calidad ha aumentado significativamente. Este auge ha llevado a la aparición de numerosas clínicas veterinarias que ofrecen una amplia gama de servicios y productos para satisfacer las necesidades de los dueños de mascotas.

"CLÍNICA PETSALUD" es una de estas clínicas veterinarias de referencia, establecida en la ciudad de Santiago en los años 80. Con más de 40 años de trayectoria, ha logrado expandirse y ahora cuenta con 4 sucursales distribuidas entre la Región Metropolitana y la Región de Valparaíso, con planes de seguir creciendo a nivel nacional.

En "CLÍNICA PETSALUD", los clientes pueden encontrar una amplia variedad de servicios y productos:

* **Atención veterinaria:** consultas generales, tratamientos especializados, vacunación, esterilizaciones, y procedimientos quirúrgicos.
* **Alimentos y suplementos:** alimentos balanceados, dietas especiales y suplementos nutricionales para diferentes especies y razas.
* **Accesorios y juguetes:** collares, correas, camas, juguetes interactivos y artículos para el confort y entretenimiento de las mascotas.
* **Servicios complementarios:** peluquería canina, baño y cuidado estético, así como programas de entrenamiento básico y guardería.

Trabajan con marcas reconocidas como Royal Canin, Hill's, Pro Plan, Bravecto, y Seresto, garantizando calidad y variedad en sus productos. Además, colaboran con laboratorios de renombre para ofrecer diagnósticos precisos y tratamientos efectivos.

### Estructura organizativa:

Cada sucursal de "CLÍNICA PETSALUD" tiene una estructura organizativa bien definida, con roles específicos para asegurar una operación eficiente:

* **Gerente de sucursal:** responsable de la supervisión general de la clínica, toma de decisiones estratégicas y cumplimiento de metas operativas y financieras.
* **Veterinarios:** atienden a las mascotas, realizan diagnósticos, prescriben tratamientos y realizan procedimientos médicos y quirúrgicos.
* **Técnicos veterinarios:** asisten a los veterinarios en consultas y procedimientos, administran medicamentos, realizan curaciones y manejan la hospitalización de pacientes.
* **Recepcionistas:** gestionan la agenda de citas, atienden a los clientes, manejan la facturación y coordinan la comunicación con los dueños de las mascotas.
* **Encargado de inventario:** controla el stock de productos y medicamentos, realiza pedidos a proveedores y coordina la recepción de mercancías.
* **Peluqueros caninos:** realizan servicios de peluquería, baño y cuidado estético de las mascotas.
* **Asistente de atención al cliente:** atiende consultas, gestiona devoluciones y asegura la satisfacción del cliente.

### Necesidades tecnológicas:

Con el objetivo de modernizar sus operaciones y mejorar la experiencia del cliente, "CLÍNICA PETSALUD" ha decidido desarrollar una aplicación backend que permita:

* **Gestión de citas y expedientes médicos:**
  * Permitir a los clientes agendar citas con veterinarios según disponibilidad.
  * Mantener un historial médico digitalizado de cada mascota, incluyendo vacunaciones, diagnósticos, tratamientos y resultados de laboratorio.
  * Automatizar recordatorios para controles médicos, vacunas y desparasitaciones.
* **Gestión de inventario y ventas:**
  * Controlar el stock de productos, medicamentos y alimentos en tiempo real en todas las sucursales.
  * Automatizar pedidos a proveedores cuando el stock esté por debajo de cierto umbral.
  * Generar reportes de productos y servicios más demandados, así como de tendencias de compra.
* **Sistema de fidelización y notificaciones:**
  * Registro y autenticación de usuarios, con perfiles de clientes y sus mascotas.
  * Implementar un sistema de puntos o recompensas por compras y servicios realizados.
  * Enviar notificaciones sobre promociones, campañas de adopción, eventos especiales y recordatorios de salud.
* **Seguridad y protección de datos:**
  * Proteger la información personal y médica de los clientes y sus mascotas.
  * Garantizar el cumplimiento de la Ley de Protección de Datos Personales en Chile.
  * Implementar mecanismos de autenticación y autorización robustos.

### Autenticación y Autorización:

* **Autorización segura:**
  * Implementar un sistema de autenticación robusto que permita a los usuarios (clientes, veterinarios y administrativos) iniciar sesión de forma segura, usando JWT.
* **Autorización Basada en Roles:**
  * Gestionar el acceso diferenciado a funcionalidades como el agendamiento de citas, la consulta y actualización de expedientes clínicos o la administración de inventario veterinario.
* **Protección de transacciones:**
  * Asegurar la integridad de las reservas de citas y compras de productos o servicios, resguardando los datos clínicos y de contacto.
* **Cumplimiento de normativas:**
  * Garantizar el cumplimiento de la Ley de Protección de Datos Personales, resguardando especialmente la información médica sensible.

---

## Entregables

Tu proyecto debe ser entregado de la siguiente manera:

### 1. Informe en formato PDF

En el AVA tendrás disponible la plantilla con la que deberás elaborar el informe, el cual deberá incluir de forma clara y estructurada la siguiente evidencia técnica:

* Configuración de los frameworks de seguridad utilizados en el backend.
* Detalle de las pruebas unitarias implementadas, incluyendo evidencias de ejecución (resultados de testing).
* Mejoras aplicadas al sistema durante el desarrollo.
* Documentación técnica de la API utilizando los estándares OpenAPI Specification (OAS) y HATEOAS.
* Capturas de pantalla o descripciones paso a paso que evidencien la implementación de cada componente solicitado.

### 2. Presentación

Deberás grabar un video explicativo utilizando la herramienta Kaltura.

> **Importante:**
>
> * Puedes descargar el instructivo de Kaltura en el siguiente enlace: https://ava.duoc.cl/bbcswebdav/xid-3577107_1
> * La duración del video debe ser de entre 7 y 10 minutos.
> * Todos los integrantes deben participar en la presentación, explicando sus aportes o responsabilidades asignadas.
> * El video debe mostrar de forma clara:
>   * El funcionamiento de la aplicación backend.
>   * La ejecución de las pruebas unitarias.
>   * La seguridad aplicada y documentación de la API.
>   * Las conclusiones del equipo respecto del proceso de desarrollo.

### 3. Enlace repositorio GitHub

* **Paso 1:** Crea un repositorio público en GitHub, sube el proyecto con todos los recursos. Asegúrate de que el repositorio esté correctamente estructurado.
* **Paso 2:** En el mismo repositorio Incluye tu video con la presentación. Si no has creado tu cuenta aún, puedes hacerlo a través del siguiente enlace: https://github.com/
* **Paso 3:** Posteriormente, desde el repositorio, deberás generar un enlace de tu proyecto *(Figura 1: Enlace de proyecto GitHub - Botón `<> Code` > `Local` > `HTTPS` > Copiar URL del repositorio, ej. `https://github.com/ClaudioDuoc/example.git`)*.
* **Paso 4:** Sube el enlace de tu proyecto GitHub al AVA.

---

> Reservados todos los derechos Fundación Instituto Profesional Duoc UC. No se permite copiar, reproducir, reeditar, descargar, publicar, emitir, difundir, de forma total o parcial la presente obra, ni su incorporación a un sistema informático, ni su transmisión en cualquier forma o por cualquier medio (electrónico, mecánico, fotocopia, grabación u otros) sin autorización previa y por escrito de Fundación Instituto Profesional Duoc UC. La infracción de dichos derechos puede constituir un delito contra la propiedad intelectual.