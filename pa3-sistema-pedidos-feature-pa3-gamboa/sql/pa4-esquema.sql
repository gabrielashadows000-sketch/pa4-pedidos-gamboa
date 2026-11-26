-- =====================================================================
-- PA4 - Cambios de esquema (MySQL / pedidosdb)
-- Con spring.jpa.hibernate.ddl-auto=update Hibernate los aplica solo al
-- arrancar; este script permite aplicarlos y auditarlos a mano.
-- =====================================================================

-- 1) pedido.revisado (boolean, valor inicial false; filas existentes quedan en false)
ALTER TABLE pedido
    ADD COLUMN revisado BOOLEAN NOT NULL DEFAULT FALSE;

-- 2) pedido_revision: trazabilidad, integridad referencial y una sola revisión por pedido
CREATE TABLE IF NOT EXISTS pedido_revision (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    pedido_id      BIGINT       NOT NULL,
    observacion    VARCHAR(500) NOT NULL,
    fecha_revision DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_pedido_revision_pedido FOREIGN KEY (pedido_id) REFERENCES pedido (id),
    CONSTRAINT uq_pedido_revision_pedido UNIQUE (pedido_id)
) ENGINE = InnoDB;

-- =====================================================================
-- Consultas de evidencia (antes / después de cada caso práctico)
-- =====================================================================
-- SELECT id, cliente, total, revisado FROM pedido ORDER BY id DESC;
-- SELECT * FROM pedido_revision ORDER BY id DESC;
-- SELECT p.id, p.revisado, COUNT(r.id) AS revisiones
--   FROM pedido p LEFT JOIN pedido_revision r ON r.pedido_id = p.id
--  GROUP BY p.id, p.revisado ORDER BY p.id DESC;
