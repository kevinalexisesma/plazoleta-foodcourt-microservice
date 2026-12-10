CREATE TABLE restaurantes (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    nombre         VARCHAR(100) NOT NULL,
    direccion      VARCHAR(255) NOT NULL,
    nit            VARCHAR(20)  NOT NULL,
    telefono       VARCHAR(13)  NOT NULL,
    url_logo       VARCHAR(500) NOT NULL,
    id_propietario BIGINT       NOT NULL,
    CONSTRAINT pk_restaurantes PRIMARY KEY (id)
);
