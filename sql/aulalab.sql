CREATE DATABASE IF NOT EXISTS aulalab_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE aulalab_db;

CREATE TABLE IF NOT EXISTS institucion (
                                           codigo VARCHAR(15) PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    correo VARCHAR(120) NOT NULL
    );

CREATE TABLE IF NOT EXISTS reserva_taller (
                                              codigo VARCHAR(15) PRIMARY KEY,
    tipo VARCHAR(20) NOT NULL,
    descripcion VARCHAR(255) NOT NULL,
    cantidad_sesiones INT NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'Pendiente',
    codigo_institucion VARCHAR(15) NOT NULL,
    participantes INT NULL,
    nivel VARCHAR(20) NULL,
    kit VARCHAR(20) NULL,
    modalidad VARCHAR(20) NULL,
    CONSTRAINT fk_reserva_institucion
    FOREIGN KEY (codigo_institucion) REFERENCES institucion(codigo)
    ON UPDATE CASCADE
    ON DELETE RESTRICT,
    CONSTRAINT chk_sesiones CHECK (cantidad_sesiones BETWEEN 1 AND 100),
    CONSTRAINT chk_estado CHECK (estado IN ('Pendiente', 'En proceso', 'Finalizada')),
    CONSTRAINT chk_tipo CHECK (tipo IN ('TallerQuimica', 'TallerRobotica'))
    );
INSERT INTO institucion (codigo, nombre, correo) VALUES
                                                     ('ENT-0001', 'Liceo Científico Sur', 'contacto@liceosur.cl'),
                                                     ('ENT-0002', 'Colegio Innovación Norte', 'talleres@colegionorte.cl');

INSERT INTO reserva_taller
(codigo, tipo, descripcion, cantidad_sesiones, estado, codigo_institucion, participantes, nivel, kit, modalidad)
VALUES
    ('LAB-0001', 'TallerQuimica', 'Laboratorio de reacciones ácido-base', 2, 'Pendiente', 'ENT-0001', 10, 'avanzado', NULL, NULL),
    ('LAB-0002', 'TallerRobotica', 'Armado y programación de sensores', 3, 'En proceso', 'ENT-0002', NULL, NULL, 'completo', 'autónoma');