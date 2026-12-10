CREATE TABLE categorias (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    nombre      VARCHAR(50)  NOT NULL,
    descripcion VARCHAR(255) NOT NULL,
    CONSTRAINT pk_categorias PRIMARY KEY (id),
    CONSTRAINT uk_categorias_nombre UNIQUE (nombre)
);

CREATE TABLE platos (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    nombre         VARCHAR(100) NOT NULL,
    id_categoria   BIGINT       NOT NULL,
    descripcion    VARCHAR(500) NOT NULL,
    precio         INT          NOT NULL,
    id_restaurante BIGINT       NOT NULL,
    url_imagen     VARCHAR(500) NOT NULL,
    activo         BOOLEAN      NOT NULL,
    CONSTRAINT pk_platos PRIMARY KEY (id),
    CONSTRAINT fk_platos_categorias FOREIGN KEY (id_categoria) REFERENCES categorias (id),
    CONSTRAINT fk_platos_restaurantes FOREIGN KEY (id_restaurante) REFERENCES restaurantes (id),
    CONSTRAINT ck_platos_precio CHECK (precio > 0)
);
