CREATE DATABASE IF NOT EXISTS labexpress;
USE labexpress;

CREATE TABLE IF NOT EXISTS paciente (
    rut VARCHAR(12) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    telefono VARCHAR(9) NOT NULL,
    direccion VARCHAR(150) NOT NULL,
    prevision_salud VARCHAR(20) NOT NULL
);

CREATE TABLE IF NOT EXISTS examen_domiciliario (
    codigo_orden VARCHAR(10) PRIMARY KEY,
    rut_paciente VARCHAR(12) NOT NULL,
    id_tipo INT NOT NULL, -- 1: Sangre, 2: Microbiológico, 3: Imagenología
    padecimiento VARCHAR(20) NOT NULL,
    urgencia VARCHAR(20) NOT NULL,
    estado VARCHAR(25) NOT NULL,
    distancia_km DOUBLE NOT NULL,
    fecha_solicitud VARCHAR(20) NOT NULL,
    arancel_total INT NOT NULL,
    cantidad_tubos INT NULL,
    requiere_ayuno BOOLEAN NULL,
    zona_anatomica VARCHAR(30) NULL,
    requiere_contraste BOOLEAN NULL,
    tipo_muestra VARCHAR(30) NULL,
    horas_incubacion INT NULL,
    CONSTRAINT fk_examen_paciente FOREIGN KEY (rut_paciente) REFERENCES paciente(rut) ON DELETE CASCADE
);