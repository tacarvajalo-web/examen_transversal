DROP DATABASE IF EXISTS labexpress;
CREATE DATABASE labexpress CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE labexpress;

CREATE TABLE paciente (
                          rut VARCHAR(10) PRIMARY KEY,
                          nombre VARCHAR(120) NOT NULL,
                          telefono CHAR(9) NOT NULL,
                          direccion VARCHAR(200) NOT NULL,
                          prevision_salud VARCHAR(20) NOT NULL
);

CREATE TABLE examen_domiciliario (
                                     codigo_orden CHAR(9) PRIMARY KEY,
                                     rut_paciente VARCHAR(10) NOT NULL,
                                     id_tipo INT NOT NULL,
                                     padecimiento VARCHAR(20) NOT NULL,
                                     urgencia VARCHAR(20) NOT NULL,
                                     estado VARCHAR(25) NOT NULL,
                                     distancia_km DECIMAL(4,1) NOT NULL,
                                     fecha_solicitud VARCHAR(30) NOT NULL,
                                     arancel_total INT NOT NULL,
                                     cantidad_tubos INT NULL,
                                     requiere_ayuno BOOLEAN NULL,
                                     zona_anatomica VARCHAR(30) NULL,
                                     requiere_contraste BOOLEAN NULL,
                                     tipo_muestra VARCHAR(30) NULL,
                                     horas_incubacion INT NULL,
                                     FOREIGN KEY (rut_paciente) REFERENCES paciente(rut)
);