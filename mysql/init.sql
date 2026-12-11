CREATE TABLE cliente (
    rut VARCHAR(12) PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL,
    telefono VARCHAR(15) NULL
);

CREATE TABLE lavado (
    id INT PRIMARY KEY AUTO_INCREMENT,
    rut_cliente VARCHAR(12) NOT NULL,
    patente VARCHAR(6) NOT NULL,
    tipo_vehiculo VARCHAR(20) NOT NULL,
    fecha_ingreso DATE NOT NULL,
    FOREIGN KEY (rut_cliente) REFERENCES cliente(rut)
);

-- Incluye solo lo básico (prelavado a presión y aspirado opcional)
CREATE TABLE basico (
    id_basico INT PRIMARY KEY AUTO_INCREMENT,
    id_lavado INT NOT NULL,
    tipo_lavado VARCHAR(20) NOT NULL,
    pasadas_agua INT,
    incluye_aspirado BOOLEAN,
    costo INT NOT NULL,
    precio_final INT NOT NULL,
    FOREIGN KEY (id_lavado) REFERENCES lavado(id)
);

-- Incluye todo lo del básico + encerado y lavado de alfombras (sin pulido ni motor)
CREATE TABLE medio (
    id_medio INT PRIMARY KEY AUTO_INCREMENT,
    id_lavado INT NOT NULL,
    tipo_lavado VARCHAR(20) NOT NULL,
    pasadas_agua INT,
    incluye_aspirado BOOLEAN,
    tipo_cera VARCHAR(20),
    cantidad_alfombras INT,
    costo INT NOT NULL,
    precio_final INT NOT NULL,
    FOREIGN KEY (id_lavado) REFERENCES lavado(id)
);

-- Incluye todo lo del medio + pulido de pintura y lavado de motor (opcional)
CREATE TABLE premium (
    id_premium INT PRIMARY KEY AUTO_INCREMENT,
    id_lavado INT NOT NULL,
    tipo_lavado VARCHAR(20) NOT NULL,
    pasadas_agua INT,
    incluye_aspirado BOOLEAN,
    tipo_cera VARCHAR(20),
    cantidad_alfombras INT,
    nivel_pulido INT,
    incluye_lavado_motor BOOLEAN,
    costo INT NOT NULL,
    precio_final INT NOT NULL,
    FOREIGN KEY (id_lavado) REFERENCES lavado(id)
);