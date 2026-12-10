-- ============================================================================
-- Script de base de datos para Stack IO Academy
-- Motor: MySQL 8.x
-- Descripción: Esquema relacional, vista de conversión y datos de ejemplo
-- ============================================================================

CREATE DATABASE IF NOT EXISTS stackio_db CHARACTER SET utf8mb4;
USE stackio_db;

CREATE TABLE IF NOT EXISTS curso (
  id_curso INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(80) NOT NULL,
  precio DECIMAL(8,2) NOT NULL
);

CREATE TABLE IF NOT EXISTS campana (
  id_campana INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(80) NOT NULL,
  canal VARCHAR(30) NOT NULL,
  presupuesto DECIMAL(10,2) NOT NULL,
  fecha_inicio DATE NOT NULL,
  fecha_fin DATE,
  id_curso INT NOT NULL,
  FOREIGN KEY (id_curso) REFERENCES curso(id_curso)
);

CREATE TABLE IF NOT EXISTS prospecto (
  id_prospecto INT AUTO_INCREMENT PRIMARY KEY,
  nombres VARCHAR(80) NOT NULL,
  correo VARCHAR(100) NOT NULL UNIQUE,
  telefono VARCHAR(15),
  estado VARCHAR(20) DEFAULT 'NUEVO',   -- NUEVO | CONTACTADO | INSCRITO
  fecha_registro DATETIME DEFAULT CURRENT_TIMESTAMP,
  id_campana INT NOT NULL,
  FOREIGN KEY (id_campana) REFERENCES campana(id_campana)
);

CREATE TABLE IF NOT EXISTS interaccion (
  id_interaccion INT AUTO_INCREMENT PRIMARY KEY,
  id_prospecto INT NOT NULL,
  tipo VARCHAR(30) NOT NULL,            -- LLAMADA | CORREO | MENSAJE
  detalle VARCHAR(200),
  fecha DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (id_prospecto) REFERENCES prospecto(id_prospecto)
);

CREATE TABLE IF NOT EXISTS usuario_interno (
  id_usuario INT AUTO_INCREMENT PRIMARY KEY,
  usuario VARCHAR(40) NOT NULL UNIQUE,
  clave_hash CHAR(60) NOT NULL,         -- BCrypt
  rol VARCHAR(20) NOT NULL              -- ASESOR | ANALISTA
);

CREATE OR REPLACE VIEW vw_conversion_campana AS
SELECT c.id_campana, c.nombre AS campana, c.canal, c.presupuesto,
       COUNT(p.id_prospecto) AS prospectos,
       SUM(p.estado = 'INSCRITO') AS inscritos
FROM campana c LEFT JOIN prospecto p ON p.id_campana = c.id_campana
GROUP BY c.id_campana, c.nombre, c.canal, c.presupuesto;

-- ============================================================================
-- Datos de ejemplo (idempotentes sobre base limpia)
-- ============================================================================

-- 2 cursos
INSERT INTO curso (id_curso, nombre, precio) VALUES
(1, 'Bootcamp Java 17 y Microservicios', 1800.00),
(2, 'Arquitectura Cloud con GCP y Docker', 2200.00);

-- 3 campañas en distintos canales
INSERT INTO campana (id_campana, nombre, canal, presupuesto, fecha_inicio, fecha_fin, id_curso) VALUES
(1, 'Lanzamiento Java Q1', 'Meta Ads', 1500.00, '2026-01-10', '2026-03-31', 1),
(2, 'Búsqueda Cloud Profesional', 'Google Ads', 2400.00, '2026-01-15', '2026-04-15', 2),
(3, 'Talento Tech B2B', 'LinkedIn Ads', 1800.00, '2026-02-01', '2026-04-30', 2);

-- 30 prospectos con distintos estados (NUEVO, CONTACTADO, INSCRITO)
INSERT INTO prospecto (nombres, correo, telefono, estado, fecha_registro, id_campana) VALUES
('Lucía Fernández Rojas', 'lucia.fernandez@correo.com', '987654321', 'INSCRITO', '2026-01-12 09:15:00', 1),
('Carlos Mendoza Paredes', 'carlos.mendoza@correo.com', '987654322', 'INSCRITO', '2026-01-14 11:20:00', 1),
('Valeria Quispe Huamán', 'valeria.quispe@correo.com', '987654323', 'CONTACTADO', '2026-01-15 16:40:00', 1),
('Diego Salazar León', 'diego.salazar@correo.com', '987654324', 'NUEVO', '2026-01-18 10:05:00', 1),
('Sofía Torres Castro', 'sofia.torres@correo.com', '987654325', 'INSCRITO', '2026-01-20 14:30:00', 1),
('Mateo Vargas Silva', 'mateo.vargas@correo.com', '987654326', 'CONTACTADO', '2026-01-22 17:10:00', 1),
('Camila Herrera Díaz', 'camila.herrera@correo.com', '987654327', 'NUEVO', '2026-01-25 08:45:00', 1),
('Andrés Morales Cruz', 'andres.morales@correo.com', '987654328', 'CONTACTADO', '2026-01-27 12:15:00', 1),
('Paula Navarro Soto', 'paula.navarro@correo.com', '987654329', 'INSCRITO', '2026-01-29 15:50:00', 1),
('Javier Castillo Peña', 'javier.castillo@correo.com', '987654330', 'NUEVO', '2026-02-01 09:30:00', 1),
('Elena Romero Vega', 'elena.romero@correo.com', '987654331', 'CONTACTADO', '2026-02-02 11:10:00', 1),
('Sebastián Ortiz Luna', 'sebastian.ortiz@correo.com', '987654332', 'NUEVO', '2026-02-03 18:00:00', 1),

('Mariana Delgado Ríos', 'mariana.delgado@correo.com', '987654333', 'INSCRITO', '2026-01-19 10:20:00', 2),
('Rodrigo Chávez Flores', 'rodrigo.chavez@correo.com', '987654334', 'INSCRITO', '2026-01-21 13:45:00', 2),
('Gabriela Medina Aguilar', 'gabriela.medina@correo.com', '987654335', 'INSCRITO', '2026-01-24 15:10:00', 2),
('Fernando Núñez Ramos', 'fernando.nunez@correo.com', '987654336', 'CONTACTADO', '2026-01-28 09:40:00', 2),
('Natalia Campos Reyes', 'natalia.campos@correo.com', '987654337', 'CONTACTADO', '2026-01-30 16:25:00', 2),
('Alejandro Guerrero Ibáñez', 'alejandro.guerrero@correo.com', '987654338', 'NUEVO', '2026-02-04 12:00:00', 2),
('Daniela Pineda Lozano', 'daniela.pineda@correo.com', '987654339', 'INSCRITO', '2026-02-05 14:15:00', 2),
('Ricardo Bravo Molina', 'ricardo.bravo@correo.com', '987654340', 'NUEVO', '2026-02-07 10:50:00', 2),
('Ximena Cordero Benítez', 'ximena.cordero@correo.com', '987654341', 'CONTACTADO', '2026-02-08 17:30:00', 2),
('Tomás Espinoza Cabrera', 'tomas.espinoza@correo.com', '987654342', 'NUEVO', '2026-02-10 08:55:00', 2),

('Renata Ponce Miranda', 'renata.ponce@correo.com', '987654343', 'INSCRITO', '2026-02-03 11:05:00', 3),
('Emilio Acosta Guzmán', 'emilio.acosta@correo.com', '987654344', 'INSCRITO', '2026-02-06 15:40:00', 3),
('Andrea Sandoval Figueroa', 'andrea.sandoval@correo.com', '987654345', 'CONTACTADO', '2026-02-09 09:20:00', 3),
('Martín Serrano Valdivia', 'martin.serrano@correo.com', '987654346', 'CONTACTADO', '2026-02-11 13:10:00', 3),
('Isabella Cortés Zamora', 'isabella.cortes@correo.com', '987654347', 'NUEVO', '2026-02-12 16:50:00', 3),
('Nicolás Mejía Tapia', 'nicolas.mejia@correo.com', '987654348', 'NUEVO', '2026-02-14 10:35:00', 3),
('Claudia Fuentes Arias', 'claudia.fuentes@correo.com', '987654349', 'CONTACTADO', '2026-02-15 14:45:00', 3),
('Hugo Villanueva Márquez', 'hugo.villanueva@correo.com', '987654350', 'NUEVO', '2026-02-16 18:20:00', 3);

-- Interacciones iniciales de ejemplo
INSERT INTO interaccion (id_prospecto, tipo, detalle, fecha) VALUES
(1, 'LLAMADA', 'Llamada de bienvenida y confirmación de matrícula en Bootcamp Java 17.', '2026-01-12 14:00:00'),
(2, 'CORREO', 'Envío de temario completo y enlace de pago.', '2026-01-14 15:30:00'),
(3, 'MENSAJE', 'Consulta por horarios nocturnos vía WhatsApp.', '2026-01-16 10:15:00'),
(13, 'LLAMADA', 'Asesoría sobre requisitos previos de Docker y GCP.', '2026-01-19 16:00:00'),
(23, 'CORREO', 'Cotización corporativa enviada para inscripción individual.', '2026-02-04 09:45:00');

-- Usuarios internos de prueba (hashes BCrypt válidos):
-- asesor1   / StackIO2026! (rol: ASESOR)
-- analista1 / StackIO2026! (rol: ANALISTA)
-- Nota: El hash corresponde a BCrypt(cost=10) de "StackIO2026!"
INSERT INTO usuario_interno (usuario, clave_hash, rol) VALUES
('asesor1', '$2a$10$ZNlwG3Mnw9YpL8VMEGqZEufNgwu5jFvt37ajFBp99HsMGHaMZX4Me', 'ASESOR'),
('analista1', '$2a$10$ZNlwG3Mnw9YpL8VMEGqZEufNgwu5jFvt37ajFBp99HsMGHaMZX4Me', 'ANALISTA');
