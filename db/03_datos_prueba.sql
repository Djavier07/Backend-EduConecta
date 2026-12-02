-- =====================================================================
-- EduConecta - 03_datos_prueba.sql
-- Datos de la sección 17 del informe: Juan Pérez, grado 10, jornada mañana.
-- Contraseña de todos los usuarios de prueba: Test1234*  (bcrypt vía pgcrypto)
-- =====================================================================

INSERT INTO usuario (nombre, apellido, correo, password, rol) VALUES
 ('Juan',  'Perez',  'juan.perez@educonecta.com',  crypt('Test1234*', gen_salt('bf', 10)), 'ESTUDIANTE'),
 ('Laura', 'Gomez',  'laura.gomez@educonecta.com', crypt('Test1234*', gen_salt('bf', 10)), 'PROFESOR'),
 ('Marta', 'Perez',  'marta.perez@educonecta.com', crypt('Test1234*', gen_salt('bf', 10)), 'ACUDIENTE');

INSERT INTO acudiente_estudiante (id_acudiente, id_estudiante)
SELECT a.id_usuario, e.id_usuario
  FROM usuario a, usuario e
 WHERE a.correo = 'marta.perez@educonecta.com' AND e.correo = 'juan.perez@educonecta.com';

INSERT INTO curso (year, grado, jornada, estado) VALUES (2026, '10', 'MANANA', 'ACTIVO');

INSERT INTO asignatura (nombre, descripcion, estado) VALUES
 ('Matematicas', 'Matemáticas grado 10', 'ACTIVA'),
 ('Espanol',     'Español grado 10',     'ACTIVA'),
 ('Ingles',      'Inglés grado 10',      'ACTIVA'),
 ('Ciencias',    'Ciencias grado 10',    'ACTIVA');

INSERT INTO curso_asignatura (id_curso, id_asignatura, periodo, year)
SELECT c.id_curso, a.id_asignatura, 'PERIODO_1', 2026 FROM curso c, asignatura a;

INSERT INTO matricula (id_usuario, id_curso, fecha_matricula, estado)
SELECT u.id_usuario, c.id_curso, CURRENT_DATE, 'ACTIVA'
  FROM usuario u, curso c WHERE u.correo = 'juan.perez@educonecta.com';

-- Las notas disparan trigger_actualizar_radar (promedio 3.25 -> VERDE)
INSERT INTO calificacion (id_usuario, id_asignatura, nota, tipo_evaluacion)
SELECT u.id_usuario, a.id_asignatura, n.nota, 'Parcial'
  FROM usuario u
  JOIN (VALUES ('Matematicas', 2.5), ('Espanol', 4.0), ('Ingles', 3.8), ('Ciencias', 2.7))
       AS n(materia, nota) ON TRUE
  JOIN asignatura a ON a.nombre = n.materia
 WHERE u.correo = 'juan.perez@educonecta.com';
