-- =====================================================================
-- EduConecta - 01_creacion_bd.sql
-- Tablas, llaves primarias, llaves foráneas, restricciones y tipos.
-- Basado en el modelo relacional del informe (sección 14).
-- La base de datos "educonecta" la crea docker-compose (POSTGRES_DB);
-- si la instalas a mano:  CREATE DATABASE educonecta;
-- =====================================================================

CREATE EXTENSION IF NOT EXISTS pgcrypto;  -- se usa en 03_datos_prueba.sql (hash bcrypt)

-- RN01, RN02: rol definido y correo único
CREATE TABLE usuario (
    id_usuario  SERIAL PRIMARY KEY,
    nombre      VARCHAR(100) NOT NULL,
    apellido    VARCHAR(100) NOT NULL,
    correo      VARCHAR(150) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    rol         VARCHAR(30)  NOT NULL
                CHECK (rol IN ('ESTUDIANTE', 'PROFESOR', 'ACUDIENTE', 'ADMINISTRADOR'))
);

CREATE TABLE curso (
    id_curso  SERIAL PRIMARY KEY,
    year      INT         NOT NULL CHECK (year BETWEEN 2000 AND 2100),
    grado     VARCHAR(30) NOT NULL,
    jornada   VARCHAR(30) NOT NULL,
    estado    VARCHAR(20) NOT NULL DEFAULT 'ACTIVO'
              CHECK (estado IN ('ACTIVO', 'INACTIVO'))
);

-- RN03: usuario y curso existentes, sin repetir la combinación
CREATE TABLE matricula (
    id_matricula    SERIAL PRIMARY KEY,
    id_usuario      INT         NOT NULL REFERENCES usuario(id_usuario),
    id_curso        INT         NOT NULL REFERENCES curso(id_curso),
    fecha_matricula DATE        NOT NULL DEFAULT CURRENT_DATE,
    estado          VARCHAR(20) NOT NULL DEFAULT 'ACTIVA'
                    CHECK (estado IN ('ACTIVA', 'INACTIVA', 'CANCELADA')),
    CONSTRAINT uq_matricula_usuario_curso UNIQUE (id_usuario, id_curso)
);

CREATE TABLE asignatura (
    id_asignatura SERIAL PRIMARY KEY,
    nombre        VARCHAR(100) NOT NULL UNIQUE,
    descripcion   TEXT,
    estado        VARCHAR(20)  NOT NULL DEFAULT 'ACTIVA'
                  CHECK (estado IN ('ACTIVA', 'INACTIVA'))
);

-- RN04: no repetir curso-asignatura-periodo-año
CREATE TABLE curso_asignatura (
    id_curso_asignatura SERIAL PRIMARY KEY,
    id_curso      INT         NOT NULL REFERENCES curso(id_curso),
    id_asignatura INT         NOT NULL REFERENCES asignatura(id_asignatura),
    periodo       VARCHAR(30) NOT NULL,
    year          INT         NOT NULL,
    CONSTRAINT uq_curso_asignatura_periodo UNIQUE (id_curso, id_asignatura, periodo, year)
);

-- RN05, RN06: usuario y asignatura existentes, nota entre 0 y 5
CREATE TABLE calificacion (
    id_calificacion SERIAL PRIMARY KEY,
    id_usuario      INT           NOT NULL REFERENCES usuario(id_usuario),
    id_asignatura   INT           NOT NULL REFERENCES asignatura(id_asignatura),
    nota            NUMERIC(3,2)  NOT NULL CHECK (nota >= 0 AND nota <= 5),
    tipo_evaluacion VARCHAR(50)   NOT NULL,
    fecha           DATE          NOT NULL DEFAULT CURRENT_DATE,
    observacion     TEXT
);
CREATE INDEX idx_calificacion_usuario ON calificacion(id_usuario);

-- RN07: estados de la citación
CREATE TABLE citacion (
    id_citacion SERIAL PRIMARY KEY,
    id_usuario  INT          NOT NULL REFERENCES usuario(id_usuario),
    fecha       DATE         NOT NULL,
    hora        TIME         NOT NULL,
    motivo      VARCHAR(255) NOT NULL,
    observacion TEXT,
    estado      VARCHAR(20)  NOT NULL DEFAULT 'PENDIENTE'
                CHECK (estado IN ('PENDIENTE', 'ATENDIDA', 'CANCELADA'))
);

-- RF09: comunicación entre usuarios asociada a un curso
CREATE TABLE comunicacion (
    id_comunicacion SERIAL PRIMARY KEY,
    id_remitente    INT          NOT NULL REFERENCES usuario(id_usuario),
    id_destinatario INT          NOT NULL REFERENCES usuario(id_usuario),
    id_curso        INT          NOT NULL REFERENCES curso(id_curso),
    asunto          VARCHAR(200) NOT NULL,
    mensaje         TEXT         NOT NULL,
    fecha_envio     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    estado          VARCHAR(20)  NOT NULL DEFAULT 'ENVIADA'
);

-- RN08, RN09: nivel y estado de la alerta
CREATE TABLE alerta_academica (
    id_alerta      SERIAL PRIMARY KEY,
    id_usuario     INT         NOT NULL REFERENCES usuario(id_usuario),
    tipo_alerta    VARCHAR(50) NOT NULL,
    nivel          VARCHAR(10) NOT NULL CHECK (nivel IN ('VERDE', 'AMARILLO', 'ROJO')),
    mensaje        TEXT        NOT NULL,
    fecha_generado TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    estado         VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE'
                   CHECK (estado IN ('PENDIENTE', 'ATENDIDA', 'CERRADA'))
);
CREATE INDEX idx_alerta_usuario_estado ON alerta_academica(id_usuario, estado);

-- ---------------------------------------------------------------------
-- AÑADIDA al modelo del informe: relación acudiente -> estudiante.
-- El informe habla de "permisos definidos" para el acudiente (HU05) pero
-- el modelo relacional no dice cómo se vincula con su estudiante.
-- ---------------------------------------------------------------------
CREATE TABLE acudiente_estudiante (
    id_acudiente  INT NOT NULL REFERENCES usuario(id_usuario),
    id_estudiante INT NOT NULL REFERENCES usuario(id_usuario),
    PRIMARY KEY (id_acudiente, id_estudiante),
    CHECK (id_acudiente <> id_estudiante)
);
