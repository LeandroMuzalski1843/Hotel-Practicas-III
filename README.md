# Integrador-Hotel

-- ======================
-- 🧍 Tabla de Usuarios
-- ======================
CREATE TABLE IF NOT EXISTS usuarios (
id INT AUTO_INCREMENT PRIMARY KEY,
nombre VARCHAR(100) NOT NULL UNIQUE,
password VARCHAR(255) NOT NULL,
rol ENUM('Administrador', 'Empleado') NOT NULL DEFAULT 'Empleado'
);

-- ======================
-- 👤 Tabla de Clientes
-- ======================
CREATE TABLE IF NOT EXISTS clientes (
id INT AUTO_INCREMENT PRIMARY KEY,
nombre VARCHAR(100) NOT NULL,
correo VARCHAR(150),
telefono VARCHAR(20),
frecuente BOOLEAN DEFAULT FALSE
);

-- ======================
-- 🏨 Tabla de Habitaciones
-- ======================
CREATE TABLE IF NOT EXISTS habitaciones (
id INT AUTO_INCREMENT PRIMARY KEY,
capacidad INT NOT NULL,
tipo VARCHAR(50) NOT NULL,
tipo_cama VARCHAR(50) NOT NULL,
caracteristicas TEXT,
precio DECIMAL(10,2) NOT NULL,
estado ENUM('Disponible', 'Ocupada', 'Mantenimiento') DEFAULT 'Disponible'
);

-- ======================
-- 📅 Tabla de Reservas
-- ======================
CREATE TABLE IF NOT EXISTS reservas (
id INT AUTO_INCREMENT PRIMARY KEY,
cliente_id INT NOT NULL,
habitacion_id INT NOT NULL,
fecha_entrada DATE NOT NULL,
fecha_salida DATE NOT NULL,
estado ENUM('Pendiente', 'Confirmada', 'Cancelada', 'Finalizada') DEFAULT 'Pendiente',
abono_inicial DECIMAL(10,2) DEFAULT 0.0,
total DECIMAL(10,2) NOT NULL,
FOREIGN KEY (cliente_id) REFERENCES clientes(id) ON DELETE CASCADE ON UPDATE CASCADE,
FOREIGN KEY (habitacion_id) REFERENCES habitaciones(id) ON DELETE CASCADE ON UPDATE CASCADE
);
