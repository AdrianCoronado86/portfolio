CREATE DATABASE IF NOT EXISTS gestor_incidencias CHARACTER SET utf8mb4;
USE gestor_incidencias;

CREATE TABLE equipos (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(80) NOT NULL,
  ubicacion VARCHAR(80)
);

CREATE TABLE incidencias (
  id INT AUTO_INCREMENT PRIMARY KEY,
  equipo_id INT NOT NULL,
  descripcion VARCHAR(500) NOT NULL,
  estado ENUM('ABIERTA','EN_CURSO','RESUELTA') NOT NULL DEFAULT 'ABIERTA',
  fecha_alta TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (equipo_id) REFERENCES equipos(id)
);

INSERT INTO equipos (nombre, ubicacion) VALUES ('PC-01', 'Oficina'), ('Impresora-01', 'Recepción');
