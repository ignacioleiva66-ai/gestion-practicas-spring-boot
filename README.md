# Sistema de Gestión de Prácticas Profesionales

API REST con **Spring Boot 4**, **Spring Data JPA (Hibernate)** y **MySQL 8**.
Asignatura: Desarrollo de Software Web II, Instituto Profesional San Sebastián (Evaluación Unidad 3).

Permite a estudiantes y profesores registrar y consultar prácticas profesionales; los profesores,
además, pueden actualizarlas y eliminarlas.

## Requisitos

- Java 25 (configurado en `pom.xml`, propiedad `java.version`)
- MySQL 8 en ejecución
- No hace falta instalar Maven: se usa el wrapper (`mvnw`)

## Cómo ejecutarlo (paso a paso)

1. **Crear la base de datos y cargar datos de prueba:**
   ```bash
   mysql -u root -p < sql-practica_profesional.sql
   ```
   Si la base ya tenía datos de pruebas anteriores, bórrelos antes (las prácticas con estados antiguos
   que no estén en el enum `EstadoPractica` no se podrán leer).
2. **Definir las credenciales** (no se guardan en el repositorio). Ver `.env.example`.
   - macOS / Linux: `export DB_USERNAME=root` y `export DB_PASSWORD=su_clave`
   - Windows (PowerShell): `$env:DB_USERNAME="root"; $env:DB_PASSWORD="su_clave"`
3. **Iniciar la aplicación:**
   ```bash
   ./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
   ```
4. La API queda en `http://localhost:8080`.
5. **Pruebas automáticas:** `./mvnw test` (usan H2 en memoria, no necesitan MySQL).

> Si la conexión falla con un error de "Public Key Retrieval", su MySQL no ofrece SSL: agregue
> `&allowPublicKeyRetrieval=true` a la variable `DB_URL` (solo para desarrollo local).

## Datos de prueba (los crea el script SQL)

| Registro | id |
|---|---|
| Estudiante (Ana Pérez) | 1 |
| Profesor supervisor (Carlos Soto) | 2 |
| Empresa (Tech Solutions SpA) | 1 |
| Jefe directo (Laura Gómez) | 1 |

## Endpoints

| Perfil | Operación | Método | Ruta | Respuesta |
|---|---|:-:|---|:-:|
| Estudiante | Agregar práctica | POST | `/api/estudiante/{estudianteId}/practicas` | 201 |
| Estudiante | Leer sus prácticas | GET | `/api/estudiante/{estudianteId}/practicas` | 200 |
| Estudiante | Leer una práctica propia | GET | `/api/estudiante/{estudianteId}/practicas/{id}` | 200 / 404 |
| Profesor | Agregar práctica a un estudiante | POST | `/api/profesor/estudiantes/{estudianteId}/practicas` | 201 |
| Profesor | Leer todas (paginado) | GET | `/api/profesor/practicas?pagina=0&tamano=20` | 200 |
| Profesor | Leer una práctica | GET | `/api/profesor/practicas/{id}` | 200 / 404 |
| Profesor | Actualizar práctica | PUT | `/api/profesor/practicas/{id}` | 200 / 404 |
| Profesor | Eliminar práctica | DELETE | `/api/profesor/practicas/{id}` | 204 / 404 |

Ejemplo de cuerpo JSON (POST y PUT). Las relaciones se indican solo con el id:

```json
{
  "fechaInicio": "2027-03-01T08:00:00",
  "fechaTermino": "2027-06-30T18:00:00",
  "descripcionActividades": "Desarrollo de módulos backend y pruebas de la plataforma.",
  "estado": "EN_REVISION",
  "supervisorId": 2,
  "empresaId": 1,
  "jefeDirectoId": 1
}
```

- `estado` es opcional: `PENDIENTE`, `EN_REVISION`, `EN_CURSO`, `FINALIZADA` o `RECHAZADA`.
  Cuando lo crea un estudiante, la práctica siempre queda `PENDIENTE`.
- El encabezado opcional `X-Usuario` (por ejemplo `carlos.soto`) queda registrado en los campos
  de auditoría `creadoPor` / `modificadoPor`. Si no se envía, se guarda `sistema`.

Formato de los errores (400, 404, 409):

```json
{
  "fecha": "2026-12-11T10:00:00",
  "estado": 400,
  "mensaje": "Los datos enviados no son válidos",
  "detalles": ["La fecha de término debe ser posterior a la fecha de inicio"]
}
```

## Estructura

```
src/main/java/com/coelgio/gestion/practicas/
├── config/       JpaAuditingConfig (auditoría: fechas y usuario)
├── controller/   PracticaController
├── dto/          PracticaRequest, PracticaResponse
├── exception/    ManejadorErrores y excepciones propias
├── model/        Usuario (abstracta) -> Estudiante, Profesor; Empresa, JefeDirecto, Practica, EstadoPractica
├── repository/   Repositorios JPA
├── service/      PracticaService (lógica de negocio y transacciones)
└── validation/   @RutChileno (validación propia)
```

## Cambios respecto a la versión anterior

- La API usa DTOs (`PracticaRequest` / `PracticaResponse`) en vez de exponer las entidades.
- Los ids de estudiante, profesor, empresa y jefe se verifican: un id inexistente responde 404 (antes, error 500).
- Regla de negocio: el jefe directo debe pertenecer a la empresa de la práctica.
- El estudiante viaja en la ruta: un estudiante solo ve sus propias prácticas por esta vía.
  No hay login, así que el control de acceso completo requeriría Spring Security.
- `estado` es un enum (`EstadoPractica`).
- Manejo central de errores con `@RestControllerAdvice`.
- Auditoría ampliada: además de las fechas, se registra quién creó y modificó la práctica.
- Validación de RUT chileno con dígito verificador y validación de teléfonos y largos.
- `@EntityGraph` y paginación para evitar consultas repetidas (problema N+1).
- Credenciales fuera del código (variables de entorno) y parámetros de seguridad y rendimiento en la conexión.
- Pruebas automáticas de validaciones y del servicio.
