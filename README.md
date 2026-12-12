# Sistema de Gestión de Prácticas Profesionales

API RESTful empresarial desarrollada con **Java 25**, **Spring Boot 4.2.0**, **Spring Data JPA (Hibernate)** y **MySQL 8.0** para gestionar, dar seguimiento y auditar el registro de prácticas profesionales de estudiantes egresados de enseñanza media técnico-profesional, con operaciones diferenciadas según el perfil de usuario (**Estudiante** y **Profesor Supervisor**).

---

## Información Académica

* **Institución:** Instituto Profesional San Sebastián (IPSS)
* **Carrera:** Técnico en Programación y Análisis de Sistemas
* **Asignatura:** Desarrollo de Software Web II – Sección 50
* **Evaluación:** Evaluación Sumativa Unidad 3
* **Docente:** Vicente Alfonso Zapata Concha
* **Repositorio:** https://github.com/ignacioleiva66-ai/gestion-practicas-spring-boot

### Integrantes del Grupo

* **Ignacio Nicolás Leiva Cordero**
* **Daniel Barrera L.**
* **Matías Ramírez P.**

---

## Logros del Equipo y Alcance Técnico

Mediante el trabajo colaborativo del grupo se logró diseñar, implementar y validar de extremo a extremo una solución backend con estándares empresariales:

* **Arquitectura en Capas y Desacoplamiento:** Se estructuró el proyecto separando responsabilidades en paquetes especializados (`config`, `controller`, `dto`, `exception`, `model`, `repository`, `service`, `validation`), utilizando DTOs inmutables tipo `record` (`PracticaRequest` y `PracticaResponse`) para proteger las entidades JPA.
* **Modelo Relacional y Herencia JPA (`JOINED`):** Se diseñó e implementó una base de datos normalizada de 6 tablas en MySQL 8 (`InnoDB`), aplicando herencia `JOINED` desde la clase base abstracta `Usuario` hacia `Estudiante` y `Profesor`, vinculadas con integridad referencial a `Empresa`, `JefeDirecto` y `Practica`.
* **Operaciones CRUD Diferenciadas por Perfil:** Se logró implementar el control funcional exigido por perfil: los estudiantes pueden registrar y consultar únicamente sus propias prácticas (creadas siempre en estado inicial `PENDIENTE`), mientras que los profesores supervisores disponen de gestión completa para registrar, listar con paginación, consultar, actualizar y eliminar prácticas.
* **Gestión Transaccional ACID y Optimización de Consultas:** Se configuró `@Transactional(readOnly = true)` a nivel de servicio y `@Transactional` con *rollback* automático en escritura. Asimismo, se incorporó `@EntityGraph` y paginación (`Pageable`) en los repositorios para evitar el problema de consultas N+1.
* **Validaciones de Integridad y Reglas de Negocio:** Se desarrolló la anotación personalizada `@RutChileno` con validación de dígito verificador mediante el algoritmo oficial **Módulo 11**, validación de coherencia temporal (`@AssertTrue` para asegurar que la fecha de término sea posterior al inicio) y verificación de negocio que exige que el jefe directo pertenezca a la empresa asignada.
* **Auditoría Automática en Tiempo Real:** Se habilitó `@EnableJpaAuditing` (`JpaAuditingConfig`) para registrar automáticamente `fecha_creacion`, `fecha_modificacion`, `creado_por` y `modificado_por` a partir del encabezado HTTP `X-Usuario` (o `sistema` por defecto).
* **Manejo Centralizado de Excepciones:** Se implementó `@RestControllerAdvice` (`ManejadorErrores`) para interceptar errores de validación, reglas de negocio, integridad de datos y recursos inexistentes, entregando respuestas JSON estandarizadas (`400`, `404` y `409`).
* **Seguridad de Conexión y Aseguramiento de Calidad:** Se externalizaron las credenciales mediante variables de entorno (`.env.example`), se configuró el pool de conexiones **HikariCP** (`PoolGestionPracticas`) con transporte cifrado (`sslMode=PREFERRED`) y `open-in-view=false`, y se validó el sistema mediante una colección de pruebas en **Postman** y una suite de **13 pruebas automatizadas en JUnit 5 + H2**.

---

## Stack Tecnológico

| Tecnología / Herramienta | Versión / Detalle | Uso en el Proyecto |
| :--- | :--- | :--- |
| **Java** | JDK 25 | Lenguaje principal de desarrollo (`records`, *pattern matching*) |
| **Spring Boot** | 4.2.0 | Framework principal (`WebMVC`, `Data JPA`, `Validation`, `Actuator`) |
| **Hibernate / Spring Data JPA** | Jakarta Persistence | Mapeo objeto-relacional, herencia `JOINED`, `@EntityGraph` y auditoría |
| **MySQL** | 8.0 (`InnoDB`) | Motor de base de datos relacional principal |
| **HikariCP** | Integrado en Spring Boot | Pool de conexiones optimizado con detección de fugas |
| **H2 Database** | En memoria (`test`) | Base de datos aislada para pruebas automáticas |
| **JUnit 5 & AssertJ** | Integrado en Spring Boot Test | Pruebas unitarias de validación y pruebas de integración |
| **Postman** | Colección YAML incluida | Pruebas funcionales de endpoints y manejo de errores HTTP |

---

## Requisitos Previos

* **Java 25** instalado y configurado en la variable `JAVA_HOME`.
* **MySQL 8.0** en ejecución local o en contenedor.
* **Maven Wrapper** incluido en el repositorio (`./mvnw` en Linux/macOS/Git Bash o `mvnw.cmd` en Windows), sin necesidad de instalar Maven globalmente.

---

## Instalación y Ejecución (Paso a Paso)

### 1. Clonar el repositorio
```bash
git clone [https://github.com/ignacioleiva66-ai/gestion-practicas-spring-boot.git](https://github.com/ignacioleiva66-ai/gestion-practicas-spring-boot.git)
cd gestion-practicas-spring-boot
```

### 2. Crear la base de datos y cargar datos de prueba
Ejecute el script SQL incluido en la raíz del proyecto:
```bash
mysql -u root -p < sql-practica_profesional.sql
```
> *Nota:* Si la base de datos contenía registros de pruebas anteriores con estados incompatibles con el enumerado `EstadoPractica`, limpie las tablas antes de ejecutar el script.

### 3. Configurar las credenciales de base de datos
Por seguridad, las contraseñas no se almacenan en el repositorio (revise `.env.example` como plantilla). Defina las variables de entorno en su terminal antes de iniciar:

* **Git Bash / Linux / macOS:**
  ```bash
  export DB_USERNAME=root
  export DB_PASSWORD=su_clave_mysql
  ```
* **Windows (PowerShell):**
  ```powershell
  $env:DB_USERNAME="root"
  $env:DB_PASSWORD="su_clave_mysql"
  ```

### 4. Iniciar la aplicación
```bash
./mvnw spring-boot:run        # En Windows CMD: mvnw.cmd spring-boot:run
```
El servidor quedará escuchando en `http://localhost:8080`.

> *Nota de desarrollo local:* Si MySQL rechaza la conexión por *"Public Key Retrieval"*, agregue `&allowPublicKeyRetrieval=true` a la variable `DB_URL`.

### 5. Ejecutar pruebas automatizadas
```bash
