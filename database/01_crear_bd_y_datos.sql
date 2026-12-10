-- Recuerdo Animal V2 (ejecutar una sola vez en una BD nueva) - MySQL Workbench
-- Ejecutar este script conectado como root (o un usuario con permisos para CREATE USER / CREATE DATABASE).

CREATE DATABASE IF NOT EXISTS recuerdo_animal_v2
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

-- Usuario local para desarrollo académico.
-- Reemplazar TU_CLAVE_DE_MYSQL por una contraseña personal antes de ejecutar.
CREATE USER IF NOT EXISTS 'recuerdo_v2'@'localhost'
  IDENTIFIED BY 'TU_CLAVE_DE_MYSQL';

GRANT ALL PRIVILEGES ON recuerdo_animal_v2.* TO 'recuerdo_v2'@'localhost';
FLUSH PRIVILEGES;

USE recuerdo_animal_v2;

CREATE TABLE IF NOT EXISTS roles (
  id BIGINT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(20) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_roles_nombre (nombre)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS usuarios (
  id BIGINT NOT NULL AUTO_INCREMENT,
  usuario VARCHAR(60) NOT NULL,
  nombre VARCHAR(100) NOT NULL,
  clave_hash VARCHAR(100) NOT NULL,
  activo BIT NOT NULL DEFAULT b'1',
  rol_id BIGINT NOT NULL,
  creado_en TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (id),
  UNIQUE KEY uk_usuarios_usuario (usuario),
  CONSTRAINT fk_usuarios_rol FOREIGN KEY (rol_id) REFERENCES roles(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS categorias (
  id BIGINT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(80) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_categorias_nombre (nombre)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS productos (
  id BIGINT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(160) NOT NULL,
  precio INT NOT NULL,
  descripcion VARCHAR(1000) NULL,
  imagen_url VARCHAR(500) NULL,
  categoria_id BIGINT NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_productos_nombre (nombre),
  KEY ix_productos_categoria (categoria_id),
  CONSTRAINT fk_productos_categoria FOREIGN KEY (categoria_id)
    REFERENCES categorias(id)
    ON UPDATE CASCADE
    ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO roles (id, nombre) VALUES
  (1, 'ADMIN'),
  (2, 'USER')
ON DUPLICATE KEY UPDATE nombre = VALUES(nombre);

-- Hash BCrypt para Admin123 y User123. Las claves no se guardan en texto plano.
INSERT INTO usuarios (id, usuario, nombre, clave_hash, activo, rol_id) VALUES
  (1, 'admin',  'Ana Muñoz',   '$2y$10$eNQ3EdfvFz18bet9b2cXbe/84sLLmrlCcMHHKyNU2lu7gpfrv3gP2', b'1', 1),
  (2, 'jperez', 'Juan Pérez',  '$2y$10$1OkNhj.1YPyM56lRZPHc0eWjRhLQbUD7tGjNO7QrveOsA7G9ICrZK', b'1', 2),
  (3, 'cbravo', 'Carlos Bravo','$2y$10$1OkNhj.1YPyM56lRZPHc0eWjRhLQbUD7tGjNO7QrveOsA7G9ICrZK', b'0', 2)
ON DUPLICATE KEY UPDATE
  nombre = VALUES(nombre), activo = VALUES(activo), rol_id = VALUES(rol_id);

INSERT INTO categorias (id,nombre) VALUES
(1,'Ánfora'),
(2,'Urna'),
(3,'Arreglo Floral'),
(4,'Fotografía');

INSERT INTO productos (id,nombre,categoria_id,precio,descripcion,imagen_url) VALUES
(1,'Ánfora Arcoíris tamaño L',1,104500,NULL,'/images/anfora-arcoiris.jpg'),
(2,'Ánfora Arcoíris tamaño M',1,87500,NULL,'/images/anfora-arcoiris.jpg'),
(3,'Ánfora Arcoíris tamaño S',1,67500,NULL,'/images/anfora-arcoiris.jpg'),
(4,'Ánfora Corazón Plata XS',1,49900,NULL,'/images/corazon-plata.jpg'),
(5,'Ánfora Gatito color Blanco',1,87500,NULL,'/images/anfora-gatito-blanco.jpg'),
(6,'Ánfora Gatito color Blanco Mini',1,57500,NULL,'/images/anfora-gatito-blanco.jpg'),
(7,'Ánfora Gatito color Burdeo',1,87500,NULL,'/images/anfora-gatito-burdeo.jpg'),
(8,'Ánfora Gatito color Negro',1,87500,NULL,'/images/g2010-negro-600x600.jpg'),
(9,'Ánfora Gatito color Negro Mini',1,57500,NULL,'/images/g2010-negro-600x600.jpg'),
(10,'Ánfora Huellas Bronce Color Blanco tamaño XS',1,30000,NULL,'/images/una-blanca.jpg'),
(11,'Ánfora Huellas Bronce Color Marfil tamaño M',1,63600,NULL,'/images/una-blanca.jpg'),
(12,'Ánfora Huellas Bronce Color Marfil tamaño S',1,53600,NULL,'/images/una-blanca.jpg'),
(13,'Ánfora Odisea Huellas color Rojo L',1,74100,NULL,'/images/WhatsApp-Image-2023-06-01-at-22.04.04-e1685672157748-300x300.jpeg'),
(14,'Ánfora Odisea Huellas color Rojo M',1,61900,NULL,'/images/WhatsApp-Image-2023-06-01-at-22.04.04-e1685672157748-300x300.jpeg'),
(15,'Ánfora Odisea Huellas color Rojo S',1,51900,NULL,'/images/WhatsApp-Image-2023-06-01-at-22.04.04-e1685672157748-300x300.jpeg'),
(16,'Urna Huella de Madera Pequeña',2,39990,NULL,'/images/WhatsApp-Image-2023-06-01-at-22.01.58-300x300.jpeg'),
(17,'Urna Huella de Madera Mediana',2,54990,NULL,'/images/WhatsApp-Image-2023-06-01-at-22.01.58-300x300.jpeg'),
(18,'Urna Recuerdo de Madera Grande',2,69990,NULL,'/images/WhatsApp-Image-2023-06-01-at-22.01.58-300x300.jpeg'),
(19,'Arreglo Floral Pequeño',3,24990,NULL,'/images/flores.jpeg'),
(20,'Arreglo Floral Mediano',3,34990,NULL,'/images/flores.jpeg'),
(21,'Arreglo Floral Grande',3,44990,NULL,'/images/flores.jpeg'),
(22,'Foto Pequeña 10 x 15 cm',4,7999,NULL,'/images/foto-recuerdo.jpeg'),
(23,'Foto Mediana 15 x 20 cm',4,11990,NULL,'/images/foto-recuerdo.jpeg'),
(24,'Foto Grande 20 x 30 cm',4,17990,NULL,'/images/foto-recuerdo.jpeg');

SELECT 'BD recuerdo_animal_v2 creada correctamente' AS resultado;
SELECT COUNT(*) AS productos FROM productos;
SELECT COUNT(*) AS categorias FROM categorias;
SELECT usuario, nombre, activo, rol_id FROM usuarios;

CREATE TABLE IF NOT EXISTS refresh_tokens (id BIGINT AUTO_INCREMENT PRIMARY KEY, hash VARCHAR(64) NOT NULL UNIQUE, usuario_id BIGINT NOT NULL, expira BIGINT NOT NULL, FOREIGN KEY(usuario_id) REFERENCES usuarios(id));
CREATE TABLE IF NOT EXISTS pedidos (id BIGINT AUTO_INCREMENT PRIMARY KEY, usuario_id BIGINT NOT NULL, nombre VARCHAR(255), correo VARCHAR(255), direccion VARCHAR(255), telefono VARCHAR(255), comuna VARCHAR(255), mascota VARCHAR(255), tipo_mascota VARCHAR(255), plan VARCHAR(255), peso VARCHAR(255), zona VARCHAR(255), fecha_servicio DATE, total BIGINT NOT NULL, fecha TIMESTAMP(6), FOREIGN KEY(usuario_id) REFERENCES usuarios(id));
CREATE TABLE IF NOT EXISTS detalles_pedido (id BIGINT AUTO_INCREMENT PRIMARY KEY, pedido_id BIGINT NOT NULL, producto_id BIGINT, nombre VARCHAR(255), cantidad INT NOT NULL, precio_unitario BIGINT NOT NULL, FOREIGN KEY(pedido_id) REFERENCES pedidos(id));
