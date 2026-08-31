-- ============================================================
-- Portalink - Esquema de base de datos (Hitos 1, 2, 3 y 4)
--   Hito 1: usuarios, estudiantes
--   Hito 2: psicologos, horarios, citas
--   Hito 3: cuestionarios, preguntas, opciones_pregunta,
--           asignaciones_cuestionario, respuestas
--   Hito 4: observaciones, recomendaciones
-- ------------------------------------------------------------
-- Este script es de REFERENCIA para revisarlo en MySQL Workbench.
-- La aplicacion tambien puede crear estas tablas sola (ddl-auto=update),
-- pero aqui puedes ver la estructura de forma explicita.
--
-- Uso en Workbench:
--   1. Conectate a la instancia local (localhost:3306).
--   2. Abre este archivo y ejecutalo (rayo amarillo).
-- ============================================================

CREATE DATABASE IF NOT EXISTS portalink
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE portalink;

-- ---------- Tabla: usuarios (cuentas de acceso) ----------
CREATE TABLE IF NOT EXISTS usuarios (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    codigo         VARCHAR(20)  NOT NULL,
    password_hash  VARCHAR(100) NOT NULL,
    rol            VARCHAR(20)  NOT NULL,
    activo         TINYINT(1)   NOT NULL DEFAULT 1,
    creado_en      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uq_usuarios_codigo UNIQUE (codigo),
    CONSTRAINT chk_usuarios_rol CHECK (rol IN ('ESTUDIANTE', 'PSICOLOGO', 'ADMIN'))
) ENGINE = InnoDB;

-- ---------- Tabla: estudiantes (datos personales) ----------
CREATE TABLE IF NOT EXISTS estudiantes (
    id                BIGINT      NOT NULL AUTO_INCREMENT,
    usuario_id        BIGINT      NOT NULL,
    nombre_completo   VARCHAR(120) NOT NULL,
    telefono          VARCHAR(20),
    fecha_nacimiento  DATE,
    grado             VARCHAR(10),
    PRIMARY KEY (id),
    CONSTRAINT uq_estudiantes_usuario UNIQUE (usuario_id),
    CONSTRAINT fk_estudiantes_usuario
        FOREIGN KEY (usuario_id) REFERENCES usuarios (id)
        ON DELETE CASCADE
) ENGINE = InnoDB;

-- ---------- Tabla: psicologos ----------
CREATE TABLE IF NOT EXISTS psicologos (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    usuario_id      BIGINT       NOT NULL,
    nombre_completo VARCHAR(120) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_psicologos_usuario UNIQUE (usuario_id),
    CONSTRAINT fk_psicologos_usuario
        FOREIGN KEY (usuario_id) REFERENCES usuarios (id)
        ON DELETE CASCADE
) ENGINE = InnoDB;

-- ---------- Tabla: horarios (disponibilidad semanal del psicologo) ----------
CREATE TABLE IF NOT EXISTS horarios (
    id           BIGINT      NOT NULL AUTO_INCREMENT,
    psicologo_id BIGINT      NOT NULL,
    dia_semana   VARCHAR(10) NOT NULL,   -- MONDAY .. FRIDAY
    hora_inicio  TIME        NOT NULL,
    hora_fin     TIME        NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_horario_psico_dia UNIQUE (psicologo_id, dia_semana),
    CONSTRAINT fk_horarios_psicologo
        FOREIGN KEY (psicologo_id) REFERENCES psicologos (id)
        ON DELETE CASCADE
) ENGINE = InnoDB;

-- ---------- Tabla: citas ----------
-- slot_key = 'fecha' + 'T' + 'hora' mientras la cita esta activa (SOLICITADA/ACEPTADA);
-- pasa a NULL al cancelar o finalizar. El indice unico (psicologo_id, slot_key) impide
-- dos citas activas en la misma franja pero libera la franja cuando deja de estar activa.
CREATE TABLE IF NOT EXISTS citas (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    estudiante_id  BIGINT       NOT NULL,
    psicologo_id   BIGINT       NOT NULL,
    fecha          DATE         NOT NULL,
    hora           TIME         NOT NULL,
    estado         VARCHAR(12)  NOT NULL,   -- SOLICITADA, ACEPTADA, CANCELADA, FINALIZADA
    motivo         VARCHAR(300),
    slot_key       VARCHAR(30),
    creada_en      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    actualizada_en DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uq_cita_slot UNIQUE (psicologo_id, slot_key),
    CONSTRAINT chk_cita_estado CHECK (estado IN ('SOLICITADA','ACEPTADA','CANCELADA','FINALIZADA')),
    CONSTRAINT fk_citas_estudiante
        FOREIGN KEY (estudiante_id) REFERENCES estudiantes (id),
    CONSTRAINT fk_citas_psicologo
        FOREIGN KEY (psicologo_id) REFERENCES psicologos (id)
) ENGINE = InnoDB;

-- ---------- Tabla: cuestionarios ----------
CREATE TABLE IF NOT EXISTS cuestionarios (
    id                        BIGINT       NOT NULL AUTO_INCREMENT,
    titulo                    VARCHAR(150) NOT NULL,
    descripcion               VARCHAR(500),
    creado_por_psicologo_id   BIGINT       NOT NULL,
    activo                    TINYINT(1)   NOT NULL DEFAULT 1,
    creado_en                 DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_cuestionarios_psicologo
        FOREIGN KEY (creado_por_psicologo_id) REFERENCES psicologos (id)
) ENGINE = InnoDB;

-- ---------- Tabla: preguntas ----------
CREATE TABLE IF NOT EXISTS preguntas (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    cuestionario_id  BIGINT       NOT NULL,
    enunciado        VARCHAR(500) NOT NULL,
    tipo             VARCHAR(12)  NOT NULL,   -- OPCION_UNICA, ABIERTA, ESCALA
    orden            INT          NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT chk_pregunta_tipo CHECK (tipo IN ('OPCION_UNICA', 'ABIERTA', 'ESCALA')),
    CONSTRAINT fk_preguntas_cuestionario
        FOREIGN KEY (cuestionario_id) REFERENCES cuestionarios (id)
        ON DELETE CASCADE
) ENGINE = InnoDB;

-- ---------- Tabla: opciones_pregunta (solo para OPCION_UNICA) ----------
CREATE TABLE IF NOT EXISTS opciones_pregunta (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    pregunta_id  BIGINT       NOT NULL,
    texto        VARCHAR(200) NOT NULL,
    orden        INT          NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_opciones_pregunta
        FOREIGN KEY (pregunta_id) REFERENCES preguntas (id)
        ON DELETE CASCADE
) ENGINE = InnoDB;

-- ---------- Tabla: asignaciones_cuestionario ----------
CREATE TABLE IF NOT EXISTS asignaciones_cuestionario (
    id               BIGINT      NOT NULL AUTO_INCREMENT,
    cuestionario_id  BIGINT      NOT NULL,
    estudiante_id    BIGINT      NOT NULL,
    estado           VARCHAR(12) NOT NULL,   -- PENDIENTE, RESPONDIDO
    asignado_en      DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    respondido_en    DATETIME,
    PRIMARY KEY (id),
    CONSTRAINT uq_asignacion_cuestionario_estudiante UNIQUE (cuestionario_id, estudiante_id),
    CONSTRAINT chk_asignacion_estado CHECK (estado IN ('PENDIENTE', 'RESPONDIDO')),
    CONSTRAINT fk_asignaciones_cuestionario
        FOREIGN KEY (cuestionario_id) REFERENCES cuestionarios (id) ON DELETE CASCADE,
    CONSTRAINT fk_asignaciones_estudiante
        FOREIGN KEY (estudiante_id) REFERENCES estudiantes (id)
) ENGINE = InnoDB;

-- ---------- Tabla: respuestas ----------
-- Segun el tipo de pregunta se llena opcion_id, texto o valor_escala.
CREATE TABLE IF NOT EXISTS respuestas (
    id             BIGINT        NOT NULL AUTO_INCREMENT,
    asignacion_id  BIGINT        NOT NULL,
    pregunta_id    BIGINT        NOT NULL,
    opcion_id      BIGINT,
    texto          VARCHAR(1000),
    valor_escala   INT,
    respondida_en  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uq_respuesta_asignacion_pregunta UNIQUE (asignacion_id, pregunta_id),
    CONSTRAINT fk_respuestas_asignacion
        FOREIGN KEY (asignacion_id) REFERENCES asignaciones_cuestionario (id) ON DELETE CASCADE,
    CONSTRAINT fk_respuestas_pregunta
        FOREIGN KEY (pregunta_id) REFERENCES preguntas (id),
    CONSTRAINT fk_respuestas_opcion
        FOREIGN KEY (opcion_id) REFERENCES opciones_pregunta (id)
) ENGINE = InnoDB;

-- ---------- Tabla: observaciones (notas privadas del psicologo) ----------
CREATE TABLE IF NOT EXISTS observaciones (
    id             BIGINT        NOT NULL AUTO_INCREMENT,
    estudiante_id  BIGINT        NOT NULL,
    psicologo_id   BIGINT        NOT NULL,
    cita_id        BIGINT,
    texto          VARCHAR(1000) NOT NULL,
    creada_en      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_observaciones_estudiante FOREIGN KEY (estudiante_id) REFERENCES estudiantes (id),
    CONSTRAINT fk_observaciones_psicologo  FOREIGN KEY (psicologo_id)  REFERENCES psicologos (id),
    CONSTRAINT fk_observaciones_cita       FOREIGN KEY (cita_id)       REFERENCES citas (id)
) ENGINE = InnoDB;

-- ---------- Tabla: recomendaciones (visibles para el estudiante) ----------
CREATE TABLE IF NOT EXISTS recomendaciones (
    id             BIGINT        NOT NULL AUTO_INCREMENT,
    estudiante_id  BIGINT        NOT NULL,
    psicologo_id   BIGINT        NOT NULL,
    cita_id        BIGINT,
    titulo         VARCHAR(150)  NOT NULL,
    texto          VARCHAR(2000) NOT NULL,
    leida          TINYINT(1)    NOT NULL DEFAULT 0,
    leida_en       DATETIME,
    creada_en      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_recomendaciones_estudiante FOREIGN KEY (estudiante_id) REFERENCES estudiantes (id),
    CONSTRAINT fk_recomendaciones_psicologo  FOREIGN KEY (psicologo_id)  REFERENCES psicologos (id),
    CONSTRAINT fk_recomendaciones_cita       FOREIGN KEY (cita_id)       REFERENCES citas (id)
) ENGINE = InnoDB;
