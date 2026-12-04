DROP DATABASE IF EXISTS playerone_db;

CREATE DATABASE playerone_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE playerone_db;


-- =====================================================================
-- 1. TABLAS DEL AVANCE 1
-- =====================================================================

-- ---------------------------------------------------------------------
-- Tabla: usuarios
-- ---------------------------------------------------------------------
CREATE TABLE usuarios (
    id              INT          NOT NULL AUTO_INCREMENT,
    nombre          VARCHAR(100) NOT NULL,
    telefono        VARCHAR(20)  NOT NULL,
    dato_adicional  VARCHAR(100) NOT NULL,
    correo          VARCHAR(100) NOT NULL,
    password_hash   VARCHAR(255) NOT NULL,
    salt            VARCHAR(100) NOT NULL,
    rol             VARCHAR(20)  NOT NULL DEFAULT 'USUARIO',
    activo          TINYINT(1)   NOT NULL DEFAULT 1,

    PRIMARY KEY (id),
    UNIQUE KEY uq_usuarios_correo (correo),
    CONSTRAINT ck_usuarios_rol    CHECK (rol IN ('ADMIN', 'USUARIO')),
    CONSTRAINT ck_usuarios_activo CHECK (activo IN (0, 1))
);


-- =====================================================================
-- 2. TABLAS NUEVAS DEL AVANCE 2
-- =====================================================================

-- ---------------------------------------------------------------------
-- Tabla: bitacora_acceso
-- ---------------------------------------------------------------------
CREATE TABLE bitacora_acceso (
    id          INT          NOT NULL AUTO_INCREMENT,
    correo      VARCHAR(100) NOT NULL,
    resultado   VARCHAR(20)  NOT NULL,
    fecha_hora  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    KEY idx_bitacora_correo (correo),
    KEY idx_bitacora_fecha (fecha_hora),
    CONSTRAINT ck_bitacora_resultado CHECK (resultado IN ('EXITOSO', 'FALLIDO'))
);

-- ---------------------------------------------------------------------
-- Entidad 1 del negocio: categorias
-- ---------------------------------------------------------------------
CREATE TABLE categorias (
    id_categoria  INT          NOT NULL AUTO_INCREMENT,
    nombre        VARCHAR(80)  NOT NULL,
    descripcion   VARCHAR(200) NULL,
    activo        TINYINT(1)   NOT NULL DEFAULT 1,

    PRIMARY KEY (id_categoria),
    UNIQUE KEY uq_categorias_nombre (nombre),
    CONSTRAINT ck_categorias_activo CHECK (activo IN (0, 1))
);

-- ---------------------------------------------------------------------
-- Entidad 2 del negocio: productos
-- ---------------------------------------------------------------------
CREATE TABLE productos (
    id_producto   INT           NOT NULL AUTO_INCREMENT,
    codigo        VARCHAR(30)   NOT NULL,
    nombre        VARCHAR(120)  NOT NULL,
    precio        DECIMAL(10,2) NOT NULL,
    stock         INT           NOT NULL DEFAULT 0,
    id_categoria  INT           NOT NULL,
    activo        TINYINT(1)    NOT NULL DEFAULT 1,

    PRIMARY KEY (id_producto),
    UNIQUE KEY uq_productos_codigo (codigo),
    CONSTRAINT fk_productos_categoria
        FOREIGN KEY (id_categoria) REFERENCES categorias (id_categoria)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT ck_productos_precio CHECK (precio > 0),
    CONSTRAINT ck_productos_stock  CHECK (stock >= 0),
    CONSTRAINT ck_productos_activo CHECK (activo IN (0, 1))
);

-- ---------------------------------------------------------------------
-- Transacción: ventas
-- ---------------------------------------------------------------------
CREATE TABLE ventas (
    id_venta        INT           NOT NULL AUTO_INCREMENT,
    fecha_venta     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    cliente_nombre  VARCHAR(120)  NOT NULL,
    total           DECIMAL(10,2) NOT NULL,

    PRIMARY KEY (id_venta),
    CONSTRAINT ck_ventas_total CHECK (total > 0)
);

-- ---------------------------------------------------------------------
-- Transacción: detalle_venta
-- ---------------------------------------------------------------------
CREATE TABLE detalle_venta (
    id_detalle       INT           NOT NULL AUTO_INCREMENT,
    id_venta         INT           NOT NULL,
    id_producto      INT           NOT NULL,
    cantidad         INT           NOT NULL,
    precio_unitario  DECIMAL(10,2) NOT NULL,
    subtotal         DECIMAL(10,2) NOT NULL,

    PRIMARY KEY (id_detalle),
    UNIQUE KEY uq_detalle_venta_producto (id_venta, id_producto),
    CONSTRAINT fk_detalle_venta
        FOREIGN KEY (id_venta) REFERENCES ventas (id_venta)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_detalle_producto
        FOREIGN KEY (id_producto) REFERENCES productos (id_producto)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT ck_detalle_cantidad CHECK (cantidad > 0),
    CONSTRAINT ck_detalle_precio   CHECK (precio_unitario > 0),
    CONSTRAINT ck_detalle_subtotal CHECK (subtotal = cantidad * precio_unitario)
);


-- =====================================================================
-- 3. DATOS DE PRUEBA
-- =====================================================================

-- ---------------------------------------------------------------------
-- 3.1 Usuarios de prueba
--
--  Correo                     Contraseña     Rol      Estado
--  prueba@playerone.com       PlayerOne123   ADMIN    Activo
--  usuario@playerone.com      Usuario123     USUARIO  Activo
--  maria.solis@playerone.com  Maria2026*     USUARIO  Activo
--  inactivo@playerone.com     Inactivo123    USUARIO  Inactivo
-- ---------------------------------------------------------------------
INSERT INTO usuarios (nombre, telefono, dato_adicional, correo, password_hash, salt, rol, activo) VALUES
('Administrador de prueba', '88888888', 'Estrategia', 'prueba@playerone.com',
 'jRsj4CAK0qNYE9gnrvVro0Or4IGowJ6aj/4WMQi6cmE=', 'vLGgJSdGqOhI8pva+fFzEA==', 'ADMIN', 1),
('Usuario de prueba', '87776655', 'Aventura', 'usuario@playerone.com',
 'BfkJ2v9Wpen8CEg//fUMtmVqO++F9iJZvACaL9itdfs=', 'xK3Zj5A0onTYgG7pPoekgQ==', 'USUARIO', 1),
('Maria Solis Vargas', '86543210', 'Deportes', 'maria.solis@playerone.com',
 'CymPD4Al6jr3fOd9DhfB4r1++gJ9LLUSbM/JBy7ClUM=', 'Rpoh9Kyj2jJURLT3LNohZQ==', 'USUARIO', 1),
('Cuenta desactivada', '85432109', 'Carreras', 'inactivo@playerone.com',
 'YfUaXVVehg20f4qnPTJ/qUP45g54cFhKKrVzJGvYbws=', 'LHaO0wdQUy+kuF/C9IGuKg==', 'USUARIO', 0);

-- ---------------------------------------------------------------------
-- 3.2 Bitácora de accesos
-- ---------------------------------------------------------------------
INSERT INTO bitacora_acceso (correo, resultado, fecha_hora) VALUES
('prueba@playerone.com',      'EXITOSO', '2026-11-20 08:15:00'),
('usuario@playerone.com',     'FALLIDO', '2026-11-20 09:02:00'),
('usuario@playerone.com',     'EXITOSO', '2026-11-20 09:03:00'),
('desconocido@correo.com',    'FALLIDO', '2026-11-21 14:40:00'),
('inactivo@playerone.com',    'FALLIDO', '2026-11-22 10:10:00'),
('maria.solis@playerone.com', 'EXITOSO', '2026-11-23 16:25:00');

-- ---------------------------------------------------------------------
-- 3.3 Categorías (10 registros)
-- ---------------------------------------------------------------------
INSERT INTO categorias (nombre, descripcion, activo) VALUES
('Consolas',             'Consolas de sobremesa y portatiles',  1),
('Controles',            'Gamepads, mandos y joysticks',        1),
('Juegos Fisicos',       'Titulos en formato disco o cartucho', 1),
('Audio Gaming',         'Audifonos y microfonos para juego',   1),
('Teclados y Ratones',   'Perifericos para PC gaming',          1),
('Sillas y Escritorios', 'Mobiliario ergonomico gamer',         1),
('Cables y Cargadores',  'Accesorios de energia y conexion',    1),
('Tarjetas de Regalo',   'Codigos y saldo digital',             1),
('Coleccionables',       'Figuras, camisetas y merchandising',  1),
('Almacenamiento',       'SSD, tarjetas SD y discos externos',  1);

-- ---------------------------------------------------------------------
-- 3.4 Productos (12 registros)
-- ---------------------------------------------------------------------
INSERT INTO productos (codigo, nombre, precio, stock, id_categoria, activo) VALUES
('PRD-001', 'Consola NextGen 1TB',                 299900.00, 15,  1, 1),
('PRD-002', 'Control Inalambrico Pro',              38500.00, 30,  2, 1),
('PRD-003', 'Aventura Galactica Edicion Estandar',  34900.00, 25,  3, 1),
('PRD-004', 'Audifonos Surround 7.1',               24500.00, 20,  4, 1),
('PRD-005', 'Teclado Mecanico RGB Compacto',        42000.00, 18,  5, 1),
('PRD-006', 'Mouse Optico 16000 DPI',               19500.00, 22,  5, 1),
('PRD-007', 'Silla Gamer Reclinable',              115000.00,  8,  6, 1),
('PRD-008', 'Cable HDMI 2.1 Trenzado 2m',            7500.00, 50,  7, 1),
('PRD-009', 'Tarjeta Regalo Tienda $20',            11500.00, 40,  8, 1),
('PRD-010', 'Figura Coleccionable Guerrero',        16000.00, 12,  9, 1),
('PRD-011', 'SSD NVMe 1TB para Consola',            62000.00, 10, 10, 1),
('PRD-012', 'Tarjeta microSD 256GB',                18500.00,  0, 10, 1);

-- ---------------------------------------------------------------------
-- 3.5 Ventas completas (3 transacciones)
-- ---------------------------------------------------------------------

-- Venta 1: Carlos Jimenez compra 1 Control Inalambrico Pro
START TRANSACTION;
INSERT INTO ventas (fecha_venta, cliente_nombre, total)
VALUES ('2026-11-24 10:30:00', 'Carlos Jimenez', 38500.00);
SET @id_venta = LAST_INSERT_ID();
INSERT INTO detalle_venta (id_venta, id_producto, cantidad, precio_unitario, subtotal) VALUES
(@id_venta, 2, 1, 38500.00, 38500.00);
UPDATE productos SET stock = stock - 1 WHERE id_producto = 2;
COMMIT;

-- Venta 2: Sofia Mora compra 2 cables HDMI y 1 mouse
START TRANSACTION;
INSERT INTO ventas (fecha_venta, cliente_nombre, total)
VALUES ('2026-11-24 15:45:00', 'Sofia Mora', 34500.00);
SET @id_venta = LAST_INSERT_ID();
INSERT INTO detalle_venta (id_venta, id_producto, cantidad, precio_unitario, subtotal) VALUES
(@id_venta, 8, 2,  7500.00, 15000.00),
(@id_venta, 6, 1, 19500.00, 19500.00);
UPDATE productos SET stock = stock - 2 WHERE id_producto = 8;
UPDATE productos SET stock = stock - 1 WHERE id_producto = 6;
COMMIT;

-- Venta 3: Diego Quesada compra 1 juego y 1 tarjeta de regalo
START TRANSACTION;
INSERT INTO ventas (fecha_venta, cliente_nombre, total)
VALUES ('2026-11-25 11:20:00', 'Diego Quesada', 46400.00);
SET @id_venta = LAST_INSERT_ID();
INSERT INTO detalle_venta (id_venta, id_producto, cantidad, precio_unitario, subtotal) VALUES
(@id_venta, 3, 1, 34900.00, 34900.00),
(@id_venta, 9, 1, 11500.00, 11500.00);
UPDATE productos SET stock = stock - 1 WHERE id_producto = 3;
UPDATE productos SET stock = stock - 1 WHERE id_producto = 9;
COMMIT;
