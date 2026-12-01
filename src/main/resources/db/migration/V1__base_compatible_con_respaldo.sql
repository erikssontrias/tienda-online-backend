-- Esquema base compatible con Dump20261130.sql.
-- IF NOT EXISTS permite adoptar esta migración en Railway sin borrar datos.

CREATE TABLE IF NOT EXISTS `categorias` (
    `id_categoria` INT NOT NULL AUTO_INCREMENT,
    `descripcion` TEXT NULL,
    `nombre` VARCHAR(100) NOT NULL,
    PRIMARY KEY (`id_categoria`),
    UNIQUE KEY `uq_categorias_nombre` (`nombre`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `pedidos` (
    `id_pedido` INT NOT NULL AUTO_INCREMENT,
    `estado` VARCHAR(255) NULL,
    `fecha` DATETIME(6) NULL,
    `id_direccion` INT NULL,
    `id_usuario` INT NULL,
    `subtotal` DECIMAL(38,2) NULL,
    `total` DECIMAL(38,2) NULL,
    PRIMARY KEY (`id_pedido`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `productos` (
    `id_producto` INT NOT NULL AUTO_INCREMENT,
    `descripcion` TEXT NULL,
    `imagen` VARCHAR(255) NULL,
    `nombre` VARCHAR(100) NOT NULL,
    `precio` DECIMAL(10,2) NOT NULL,
    `sku` VARCHAR(50) NOT NULL,
    `id_categoria` INT NOT NULL,
    PRIMARY KEY (`id_producto`),
    UNIQUE KEY `uq_productos_sku` (`sku`),
    KEY `ix_productos_categoria` (`id_categoria`),
    CONSTRAINT `fk_productos_categoria`
        FOREIGN KEY (`id_categoria`) REFERENCES `categorias` (`id_categoria`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS `detalle_pedido` (
    `id_variante` INT NOT NULL,
    `cantidad` INT NULL,
    `precio_unitario` DECIMAL(38,2) NULL,
    `subtotal` DECIMAL(38,2) NULL,
    `id_pedido` INT NOT NULL,
    `id_producto` INT NULL,
    PRIMARY KEY (`id_variante`, `id_pedido`),
    KEY `ix_detalle_pedido_pedido` (`id_pedido`),
    KEY `ix_detalle_pedido_producto` (`id_producto`),
    CONSTRAINT `fk_detalle_pedido_pedido`
        FOREIGN KEY (`id_pedido`) REFERENCES `pedidos` (`id_pedido`),
    CONSTRAINT `fk_detalle_pedido_producto`
        FOREIGN KEY (`id_producto`) REFERENCES `productos` (`id_producto`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
