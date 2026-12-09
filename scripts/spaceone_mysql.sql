-- ==========================================
-- SPACEONE
-- Sistema de Reservas Corporativas
-- Base de datos MySQL
-- ==========================================

CREATE DATABASE IF NOT EXISTS spaceone
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE spaceone;

-- ==========================================
-- TABLA EMPRESA
-- ==========================================

CREATE TABLE IF NOT EXISTS empresa (
                                       id INT AUTO_INCREMENT PRIMARY KEY,
                                       rut VARCHAR(15) NOT NULL UNIQUE,
    razon_social VARCHAR(100) NOT NULL,
    correo VARCHAR(100) NOT NULL,
    telefono VARCHAR(20) NOT NULL
    );

-- ==========================================
-- TABLA SALA
-- ==========================================

CREATE TABLE IF NOT EXISTS sala (
                                    id INT AUTO_INCREMENT PRIMARY KEY,
                                    codigo VARCHAR(20) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    tipo VARCHAR(20) NOT NULL,
    capacidad INT NOT NULL,
    activa BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT chk_tipo_sala
    CHECK (tipo IN ('ESTANDAR', 'DIRECTORIO')),

    CONSTRAINT chk_capacidad_sala
    CHECK (
(tipo = 'ESTANDAR'
 AND capacidad BETWEEN 1 AND 8)
    OR
(tipo = 'DIRECTORIO'
 AND capacidad BETWEEN 1 AND 20)
    )
    );

-- ==========================================
-- TABLA RESERVA
-- ==========================================

CREATE TABLE IF NOT EXISTS reserva (
                                       id INT AUTO_INCREMENT PRIMARY KEY,

                                       empresa_id INT NOT NULL,
                                       sala_id INT NOT NULL,

                                       fecha DATE NOT NULL,
                                       hora_inicio TIME NOT NULL,
                                       duracion_horas INT NOT NULL,
                                       asistentes INT NOT NULL,

                                       estado VARCHAR(20) NOT NULL
    DEFAULT 'PENDIENTE',

    proyector BOOLEAN NOT NULL DEFAULT FALSE,
    asistencia_tecnica BOOLEAN NOT NULL DEFAULT FALSE,

    CONSTRAINT fk_reserva_empresa
    FOREIGN KEY (empresa_id)
    REFERENCES empresa(id),

    CONSTRAINT fk_reserva_sala
    FOREIGN KEY (sala_id)
    REFERENCES sala(id),

    CONSTRAINT chk_duracion
    CHECK (duracion_horas BETWEEN 1 AND 8),

    CONSTRAINT chk_asistentes
    CHECK (asistentes > 0),

    CONSTRAINT chk_estado
    CHECK (estado IN (
           'PENDIENTE',
           'CONFIRMADA',
           'EN_CURSO',
           'FINALIZADA',
           'CANCELADA'
                     ))
    );

-- ==========================================
-- SALAS INICIALES DE SPACEONE
-- ==========================================

INSERT IGNORE INTO sala
(codigo, nombre, tipo, capacidad, activa)
VALUES
('EST-01', 'Sala Norte', 'ESTANDAR', 8, TRUE),
('EST-02', 'Sala Sur', 'ESTANDAR', 8, TRUE),
('DIR-01', 'Directorio Ejecutivo', 'DIRECTORIO', 20, TRUE),
('DIR-02', 'Directorio Central', 'DIRECTORIO', 20, TRUE);
