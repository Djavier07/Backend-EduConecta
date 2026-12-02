-- =====================================================================
-- EduConecta - 02_funciones_triggers.sql
-- Trigger del Radar Académico (RN10, RN11, RN12).
-- PostgreSQL solo persiste y calcula: NO envía notificaciones (RN13).
--   VERDE >= 3.0 | AMARILLO >= 2.5 y < 3.0 | ROJO < 2.5
-- =====================================================================

CREATE OR REPLACE FUNCTION fn_actualizar_radar() RETURNS TRIGGER AS $$
DECLARE
    v_promedio NUMERIC;
    v_nivel    VARCHAR(10);
    v_mensaje  TEXT;
    v_materia  VARCHAR(100);
BEGIN
    -- 1. Promedio con todas las calificaciones del usuario (RN10)
    SELECT AVG(nota) INTO v_promedio
      FROM calificacion
     WHERE id_usuario = NEW.id_usuario;

    -- 2. Clasificar estado (RN11)
    IF v_promedio >= 3.0 THEN
        v_nivel := 'VERDE';
    ELSIF v_promedio >= 2.5 THEN
        v_nivel := 'AMARILLO';
    ELSE
        v_nivel := 'ROJO';
    END IF;

    -- 3. Materia con mayor dificultad (menor promedio)
    SELECT a.nombre INTO v_materia
      FROM calificacion c
      JOIN asignatura a ON a.id_asignatura = c.id_asignatura
     WHERE c.id_usuario = NEW.id_usuario
     GROUP BY a.nombre
     ORDER BY AVG(c.nota) ASC, a.nombre ASC
     LIMIT 1;

    v_mensaje := 'Promedio académico: ' || ROUND(v_promedio, 2)
              || '. Materia con mayor dificultad: ' || COALESCE(v_materia, 'N/A') || '.';

    -- Si ya hay una alerta pendiente idéntica (p. ej. carga masiva de notas en un solo INSERT,
    -- donde el trigger corre una vez por fila pero todas ven el mismo promedio), no se duplica.
    IF EXISTS (SELECT 1 FROM alerta_academica
                WHERE id_usuario = NEW.id_usuario
                  AND tipo_alerta = 'RADAR_ACADEMICO'
                  AND estado = 'PENDIENTE'
                  AND nivel = v_nivel
                  AND mensaje = v_mensaje) THEN
        RETURN NEW;
    END IF;

    -- 4. Cerrar alertas pendientes del Radar (RN12)
    UPDATE alerta_academica
       SET estado = 'CERRADA'
     WHERE id_usuario = NEW.id_usuario
       AND tipo_alerta = 'RADAR_ACADEMICO'
       AND estado = 'PENDIENTE';

    -- 5. Registrar nueva alerta
    INSERT INTO alerta_academica (id_usuario, tipo_alerta, nivel, mensaje, estado)
    VALUES (NEW.id_usuario, 'RADAR_ACADEMICO', v_nivel, v_mensaje, 'PENDIENTE');

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trigger_actualizar_radar ON calificacion;
CREATE TRIGGER trigger_actualizar_radar
    AFTER INSERT OR UPDATE ON calificacion
    FOR EACH ROW
    EXECUTE FUNCTION fn_actualizar_radar();
