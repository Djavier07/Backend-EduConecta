# EduConecta – API Spring Boot

Plataforma de seguimiento académico y comunicación (SENA, Ficha 3410706), construida a partir del
*Informe de Análisis de Requisitos y Diseño de Base de Datos*. Su elemento diferencial es el
**Radar Académico**: promedio + semáforo (VERDE / AMARILLO / ROJO) + alertas.

- Java 17 · Spring Boot 3.3 · Spring Data JPA · Spring Security (HTTP Basic + roles) · PostgreSQL 16
- Arquitectura del informe (sección 25): **PostgreSQL** persiste, valida y ejecuta el trigger del Radar;
  el **backend** aporta autenticación, autorización y lógica; **no se envían notificaciones externas**
  (RN13), solo se registran comunicaciones.

## Cómo ejecutarlo

```bash
docker compose up -d        # PostgreSQL con los scripts db/01, 02 y 03 ya cargados
mvn spring-boot:run
mvn test                    # pruebas unitarias
```

Sin Docker: crea la base `educonecta` y el usuario `educonecta`/`educonecta` (o cambia `DB_URL`, `DB_USER`,
`DB_PASSWORD`) y ejecuta en orden `db/01_creacion_bd.sql`, `02_funciones_triggers.sql` y `03_datos_prueba.sql`.

| Usuario | Correo | Contraseña | Rol |
|---|---|---|---|
| Administrador (lo crea la app al arrancar) | `admin@educonecta.com` | `Admin123*` | ADMINISTRADOR |
| Juan Perez (datos de prueba) | `juan.perez@educonecta.com` | `Test1234*` | ESTUDIANTE |
| Laura Gomez | `laura.gomez@educonecta.com` | `Test1234*` | PROFESOR |
| Marta Perez (acudiente de Juan) | `marta.perez@educonecta.com` | `Test1234*` | ACUDIENTE |

Cambia la contraseña del administrador con `ADMIN_CORREO` / `ADMIN_PASSWORD` antes de usarlo en serio.

Prueba rápida del Radar con los datos del informe (Matemáticas 2.5, Español 4.0, Inglés 3.8, Ciencias 2.7):

```bash
curl -u juan.perez@educonecta.com:Test1234* http://localhost:8080/api/estudiantes/1/radar
# -> promedio 3.25, nivel VERDE, materiasQueRequierenAtencion: Matematicas (2.50), Ciencias (2.70)
```

## Endpoints

Todos requieren autenticación (HTTP Basic).

| Método y ruta | Quién | Requisito |
|---|---|---|
| `GET /api/auth/me` | cualquiera | – |
| `POST/GET/PUT /api/usuarios`, `GET /api/usuarios/{id}`, `POST /api/usuarios/{acudiente}/estudiantes/{estudiante}` | ADMINISTRADOR | RF01 / HU01 |
| `POST/PUT /api/cursos`; `GET /api/cursos`, `GET /api/cursos/{id}` | ADMIN escribe; todos leen | RF02 |
| `POST/PUT /api/asignaturas`; `GET /api/asignaturas` | ADMIN escribe; todos leen | RF04 |
| `POST/GET /api/cursos/{id}/asignaturas` | ADMIN crea; todos leen | RF04 |
| `POST /api/matriculas`, `PATCH /api/matriculas/{id}/estado`, `GET /api/cursos/{id}/matriculas` | ADMIN (el GET también PROFESOR) | RF03 |
| `POST /api/calificaciones`, `PUT /api/calificaciones/{id}` | PROFESOR | RF05 / HU02 |
| `GET /api/estudiantes/{id}/calificaciones` | PROFESOR, el propio estudiante, su acudiente | HU02 |
| `GET /api/estudiantes/{id}/radar` | ídem | RF06, RF07 / HU03 |
| `GET /api/estudiantes/{id}/alertas`, `PATCH /api/alertas/{id}/estado` | ídem (el PATCH solo PROFESOR) | HU04 |
| `POST /api/citaciones`, `PATCH /api/citaciones/{id}/estado` | PROFESOR | RF08 |
| `GET /api/estudiantes/{id}/citaciones` | PROFESOR, el propio estudiante, su acudiente | RF08 / HU05 |
| `POST /api/comunicaciones` | PROFESOR, ADMINISTRADOR | RF09 |
| `GET /api/comunicaciones/recibidas` | cualquiera | RF09 |
| `GET /api/comunicaciones/enviadas` | PROFESOR, ADMINISTRADOR | RF09 |

Errores: 400 (validación / regla de negocio), 401, 403, 404, 409 (duplicados), con cuerpo `{timestamp,status,error,message,detalles}`.

## Reglas de negocio implementadas

RN01 rol limitado a 4 valores · RN02 correo único · RN03 matrícula única usuario-curso · RN04 curso-asignatura-periodo-año único ·
RN05 calificación con usuario y asignatura existentes · RN06 nota 0–5 (validación + `CHECK`) · RN07 estados de citación ·
RN08/RN09 niveles y estados de alerta · RN10/RN11 promedio y semáforo (`RadarCalculator` en Java y `fn_actualizar_radar()` en SQL,
con la misma lógica) · RN12 `trigger_actualizar_radar` cierra las alertas pendientes y registra una nueva · RN13 sin envío de notificaciones.

## Decisiones que NO estaban en el informe (revísalas)

1. **Tabla `acudiente_estudiante`**: el modelo relacional no dice cómo se vincula un acudiente con su estudiante, y HU05 exige
   que el acudiente consulte "sus" citaciones. La añadí; el ADMINISTRADOR crea el vínculo.
2. **Datos académicos solo para PROFESOR, el estudiante y su acudiente**; el ADMINISTRADOR gestiona usuarios/cursos/asignaturas
   pero no ve notas (el informe solo le da gestión y configuración).
3. **Matrículas, calificaciones y citaciones solo para usuarios con rol ESTUDIANTE**; no se matricula en cursos INACTIVOS ni se califica en asignaturas INACTIVAS.
4. **Materia que requiere atención** = promedio de esa materia < 3.0 (el informe usa `nota < 3.0` en su consulta).
5. **Trigger idempotente**: si ya hay una alerta pendiente idéntica (mismo nivel y mensaje) no crea otra, para que una carga masiva de notas no genere duplicados.
6. **Hash de contraseñas con BCrypt** (el diccionario de datos solo dice `VARCHAR(255)`); los usuarios de prueba usan `pgcrypto`.
7. `spring.jpa.hibernate.ddl-auto=none`: el esquema lo gobiernan los scripts SQL, no Hibernate.
8. Los documentos del informe tienen inconsistencias (diccionario con tablas mal rotuladas, trazabilidad RF↔HU cruzada, `NOTIFICACION` descartada);
   se siguió el **modelo relacional de la sección 14** como fuente de verdad.

## Estructura

```
db/                      scripts 01 (tablas), 02 (trigger), 03 (datos de prueba), 04 (consultas)
src/main/java/.../
  domain/                entidades JPA y enums
  repository/            Spring Data
  dto/                   Requests / Responses (records)
  service/               lógica de negocio, RadarCalculator, AccesoService
  web/                   controladores REST
  security/, config/     Spring Security, administrador inicial
  exception/             errores de negocio y manejador global
src/test/java/...        RadarCalculatorTest, RadarServiceTest, CalificacionServiceTest, RequestsValidationTest
```
