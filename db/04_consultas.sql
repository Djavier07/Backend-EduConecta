-- EduConecta - 04_consultas.sql (consultas de la sección 18; solo lectura)

-- Consultar calificaciones
SELECT u.nombre || ' ' || u.apellido AS estudiante, c.grado, c.jornada,
       a.nombre AS asignatura, cal.nota, cal.tipo_evaluacion
  FROM usuario u
  JOIN matricula m ON m.id_usuario = u.id_usuario
  JOIN curso c ON c.id_curso = m.id_curso
  JOIN calificacion cal ON cal.id_usuario = u.id_usuario
  JOIN asignatura a ON a.id_asignatura = cal.id_asignatura;

-- Calcular promedio por estudiante
SELECT u.nombre || ' ' || u.apellido AS estudiante, ROUND(AVG(c.nota), 2) AS promedio
  FROM calificacion c JOIN usuario u ON u.id_usuario = c.id_usuario
 GROUP BY u.id_usuario, u.nombre, u.apellido;

-- Materias con bajo rendimiento (nota < 3.0)
SELECT u.nombre || ' ' || u.apellido AS estudiante, a.nombre AS asignatura, c.nota
  FROM calificacion c
  JOIN usuario u ON c.id_usuario = u.id_usuario
  JOIN asignatura a ON c.id_asignatura = a.id_asignatura
 WHERE c.nota < 3.0;

-- Consultar alertas
SELECT u.nombre || ' ' || u.apellido AS estudiante, al.nivel, al.mensaje, al.fecha_generado, al.estado
  FROM alerta_academica al JOIN usuario u ON u.id_usuario = al.id_usuario
 ORDER BY al.fecha_generado DESC;
