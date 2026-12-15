CREATE TABLE pedidos (
    id             BIGINT      NOT NULL AUTO_INCREMENT,
    id_cliente     BIGINT      NOT NULL,
    id_restaurante BIGINT      NOT NULL,
    estado         VARCHAR(20) NOT NULL,
    fecha          DATETIME    NOT NULL,
    CONSTRAINT pk_pedidos PRIMARY KEY (id),
    CONSTRAINT fk_pedidos_restaurantes FOREIGN KEY (id_restaurante) REFERENCES restaurantes (id)
);

CREATE UNIQUE INDEX uk_pedidos_cliente_en_proceso
    ON pedidos ((CASE WHEN estado IN ('PENDING', 'IN_PREPARATION', 'READY') THEN id_cliente END));

CREATE TABLE pedidos_platos (
    id_pedido BIGINT NOT NULL,
    id_plato  BIGINT NOT NULL,
    cantidad  INT    NOT NULL,
    CONSTRAINT pk_pedidos_platos PRIMARY KEY (id_pedido, id_plato),
    CONSTRAINT fk_pedidos_platos_pedidos FOREIGN KEY (id_pedido) REFERENCES pedidos (id),
    CONSTRAINT fk_pedidos_platos_platos FOREIGN KEY (id_plato) REFERENCES platos (id),
    CONSTRAINT ck_pedidos_platos_cantidad CHECK (cantidad > 0)
);
