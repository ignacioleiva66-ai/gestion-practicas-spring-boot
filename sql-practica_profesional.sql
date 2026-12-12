-- ============================================================
-- SISTEMA DE GESTIÓN DE PRÁCTICAS PROFESIONALES
-- Script de base de datos (MySQL 8)
--
-- Las tablas coinciden con las entidades JPA del proyecto
-- (paquete com.coelgio.gestion.practicas.model).
--
-- Uso desde la terminal:
--   mysql -u root -p < sql-practica_profesional.sql
--
-- Los RUT de los datos de prueba tienen dígito verificador válido (la API valida el RUT).
--
-- Nota: con spring.jpa.hibernate.ddl-auto=update, Hibernate también
-- crea estas tablas al iniciar la aplicación. Este script permite
-- crear la base y cargar los datos de prueba sin depender de eso.
-- ============================================================

CREATE DATABASE IF NOT EXISTS gestion_practicas CHARACTER SET utf8mb4;
USE gestion_practicas;
SET NAMES utf8mb4;

-- ============================================================
-- 1. TABLA: USUARIOS (clase abstracta Usuario)
-- Herencia JOINED: guarda los datos comunes de estudiantes y profesores
-- ============================================================

CREATE TABLE IF NOT EXISTS usuarios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    rut VARCHAR(12) NOT NULL UNIQUE,
    nombre_completo VARCHAR(100) NOT NULL,
    correo VARCHAR(100) NOT NULL UNIQUE,
    telefono VARCHAR(20),

    -- Auditoría (@CreatedDate / @LastModifiedDate)
    fecha_creacion DATETIME(6) NOT NULL,
    fecha_modificacion DATETIME(6)
) ENGINE = InnoDB;

-- ============================================================
-- 2. TABLA: ESTUDIANTES (Estudiante extends Usuario)
-- Su id es el mismo id de la fila en usuarios
-- ============================================================

CREATE TABLE IF NOT EXISTS estudiantes (
    id BIGINT PRIMARY KEY,
    carrera VARCHAR(100) NOT NULL,

    CONSTRAINT fk_estudiante_usuario FOREIGN KEY (id) REFERENCES usuarios (id)
) ENGINE = InnoDB;

-- ============================================================
-- 3. TABLA: PROFESORES (Profesor extends Usuario)
-- ============================================================

CREATE TABLE IF NOT EXISTS profesores (
    id BIGINT PRIMARY KEY,
    departamento VARCHAR(100) NOT NULL,

    CONSTRAINT fk_profesor_usuario FOREIGN KEY (id) REFERENCES usuarios (id)
) ENGINE = InnoDB;

-- ============================================================
-- 4. TABLA: EMPRESAS
-- ============================================================

CREATE TABLE IF NOT EXISTS empresas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    rut VARCHAR(12) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    direccion VARCHAR(200) NOT NULL,
    correo VARCHAR(100) NOT NULL UNIQUE,
    telefono VARCHAR(20),

    -- Auditoría
    fecha_creacion DATETIME(6) NOT NULL,
    fecha_modificacion DATETIME(6)
) ENGINE = InnoDB;

-- ============================================================
-- 5. TABLA: JEFES DIRECTOS (supervisor dentro de la empresa)
-- Una empresa tiene muchos jefes directos
-- ============================================================

CREATE TABLE IF NOT EXISTS jefes_directos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    cargo VARCHAR(100) NOT NULL,
    correo VARCHAR(100) NOT NULL UNIQUE,
    telefono VARCHAR(20),
    empresa_id BIGINT NOT NULL,

    -- Auditoría
    fecha_creacion DATETIME(6) NOT NULL,
    fecha_modificacion DATETIME(6),

    CONSTRAINT fk_jefe_empresa FOREIGN KEY (empresa_id) REFERENCES empresas (id)
) ENGINE = InnoDB;

-- ============================================================
-- 6. TABLA PRINCIPAL: PRÁCTICAS PROFESIONALES
-- ============================================================

CREATE TABLE IF NOT EXISTS practicas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    fecha_inicio DATETIME(6) NOT NULL,
    fecha_termino DATETIME(6) NOT NULL,
    descripcion_actividades VARCHAR(2000) NOT NULL,
    -- Valores válidos: PENDIENTE, EN_REVISION, EN_CURSO, FINALIZADA, RECHAZADA (enum EstadoPractica)
    estado VARCHAR(50) NOT NULL,

    -- Claves foráneas
    estudiante_id BIGINT NOT NULL,
    profesor_supervisor_id BIGINT NOT NULL,
    empresa_id BIGINT NOT NULL,
    jefe_directo_id BIGINT NOT NULL,

    -- Auditoría (cuándo y quién)
    fecha_creacion DATETIME(6) NOT NULL,
    fecha_modificacion DATETIME(6) NOT NULL,
    creado_por VARCHAR(100),
    modificado_por VARCHAR(100),

    -- Integridad referencial: no se puede borrar un registro usado por una práctica
    CONSTRAINT fk_practica_estudiante FOREIGN KEY (estudiante_id) REFERENCES estudiantes (id),
    CONSTRAINT fk_practica_profesor FOREIGN KEY (profesor_supervisor_id) REFERENCES profesores (id),
    CONSTRAINT fk_practica_empresa FOREIGN KEY (empresa_id) REFERENCES empresas (id),
    CONSTRAINT fk_practica_jefe FOREIGN KEY (jefe_directo_id) REFERENCES jefes_directos (id)
) ENGINE = InnoDB;

-- ============================================================
-- 7. DATOS DE PRUEBA
-- Se usa LAST_INSERT_ID() para no depender de ids fijos.
-- Ejecutar sobre tablas vacías: el RUT y los correos son únicos.
-- ============================================================

START TRANSACTION;

-- Estudiante
INSERT INTO usuarios (rut, nombre_completo, correo, telefono, fecha_creacion, fecha_modificacion)
VALUES ('20123456-5', 'Ana Pérez', 'ana.perez@colegio.cl', '+56911111111', NOW(), NOW());
SET @estudiante_id = LAST_INSERT_ID();
INSERT INTO estudiantes (id, carrera) VALUES (@estudiante_id, 'Técnico en Programación');

-- Profesor supervisor
INSERT INTO usuarios (rut, nombre_completo, correo, telefono, fecha_creacion, fecha_modificacion)
VALUES ('12987654-9', 'Carlos Soto', 'carlos.soto@colegio.cl', '+56922222222', NOW(), NOW());
SET @profesor_id = LAST_INSERT_ID();
INSERT INTO profesores (id, departamento) VALUES (@profesor_id, 'Informática');

-- Empresa
INSERT INTO empresas (rut, nombre, direccion, telefono, correo, fecha_creacion, fecha_modificacion)
VALUES ('76543210-3', 'Tech Solutions SpA', 'Av. Providencia 1234', '+56223334444', 'contacto@tech.cl', NOW(), NOW());
SET @empresa_id = LAST_INSERT_ID();

-- Jefe directo
INSERT INTO jefes_directos (nombre, cargo, telefono, correo, empresa_id, fecha_creacion, fecha_modificacion)
VALUES ('Laura Gómez', 'Jefa de Desarrollo', '+56933333333', 'laura@tech.cl', @empresa_id, NOW(), NOW());
SET @jefe_id = LAST_INSERT_ID();

-- Práctica de ejemplo
INSERT INTO practicas (fecha_inicio, fecha_termino, descripcion_actividades, estado,
                       estudiante_id, profesor_supervisor_id, empresa_id, jefe_directo_id,
                       fecha_creacion, fecha_modificacion, creado_por, modificado_por)
VALUES ('2026-12-10 09:00:00', '2027-02-10 18:00:00',
        'Desarrollo de endpoints REST y pruebas en Spring Boot.', 'EN_REVISION',
        @estudiante_id, @profesor_id, @empresa_id, @jefe_id, NOW(), NOW(), 'sistema', 'sistema');

COMMIT;

-- Ids generados (usarlos en el JSON de Postman)
SELECT @estudiante_id AS estudiante, @profesor_id AS supervisor, @empresa_id AS empresa, @jefe_id AS jefeDirecto;
