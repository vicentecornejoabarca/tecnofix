DROP DATABASE IF EXISTS tecnofix;
CREATE DATABASE tecnofix CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE tecnofix;

CREATE TABLE cliente (
    id INT AUTO_INCREMENT PRIMARY KEY,
    rut VARCHAR(12) NOT NULL UNIQUE,
    nombre_completo VARCHAR(120) NOT NULL,
    telefono CHAR(9) NOT NULL
);

CREATE TABLE tipo_equipo (
    id INT PRIMARY KEY,
    nombre VARCHAR(30) NOT NULL UNIQUE
);

CREATE TABLE estado_orden (
    id INT PRIMARY KEY,
    nombre VARCHAR(30) NOT NULL UNIQUE,
    orden_flujo INT NOT NULL UNIQUE
);

CREATE TABLE orden_reparacion (
    id INT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(8) NOT NULL UNIQUE,
    id_cliente INT NOT NULL,
    id_tipo_equipo INT NOT NULL,
    id_estado INT NOT NULL,
    falla_reportada VARCHAR(255) NOT NULL,
    costo_base_revision DOUBLE NOT NULL,
    urgente TINYINT(1) NOT NULL DEFAULT 0,
    sistema_operativo VARCHAR(20) NULL,
    requiere_cambio_pantalla TINYINT(1) NULL,
    almacenamiento_gb INT NULL,
    tipo_mantencion VARCHAR(20) NULL,
    CONSTRAINT fk_orden_cliente FOREIGN KEY (id_cliente) REFERENCES cliente(id),
    CONSTRAINT fk_orden_tipo FOREIGN KEY (id_tipo_equipo) REFERENCES tipo_equipo(id),
    CONSTRAINT fk_orden_estado FOREIGN KEY (id_estado) REFERENCES estado_orden(id)
);

INSERT INTO tipo_equipo (id, nombre) VALUES
(1, 'Smartphone'),
(2, 'Notebook');

INSERT INTO estado_orden (id, nombre, orden_flujo) VALUES
(1, 'Recibido', 1),
(2, 'En diagnóstico', 2),
(3, 'Reparado', 3),
(4, 'Entregado', 4);
