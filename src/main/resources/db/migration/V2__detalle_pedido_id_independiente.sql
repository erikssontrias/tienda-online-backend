-- La cesta actual usa productos (no variantes). Una clave propia por renglón
-- permite guardar varios productos dentro del mismo pedido y conserva los datos.
ALTER TABLE `detalle_pedido`
    ADD COLUMN `id_detalle` INT NOT NULL AUTO_INCREMENT FIRST,
    ADD UNIQUE KEY `uq_detalle_pedido_id_detalle` (`id_detalle`);

ALTER TABLE `detalle_pedido`
    DROP PRIMARY KEY,
    DROP INDEX `uq_detalle_pedido_id_detalle`,
    ADD PRIMARY KEY (`id_detalle`),
    MODIFY COLUMN `id_variante` INT NULL;
