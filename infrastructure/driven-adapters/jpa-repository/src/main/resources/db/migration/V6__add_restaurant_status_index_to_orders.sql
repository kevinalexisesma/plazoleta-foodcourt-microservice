CREATE INDEX idx_pedidos_restaurante_estado_fecha
    ON pedidos (id_restaurante, estado, fecha);
