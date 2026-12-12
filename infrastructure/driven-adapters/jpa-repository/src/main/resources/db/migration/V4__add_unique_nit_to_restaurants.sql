ALTER TABLE restaurantes
    ADD CONSTRAINT uk_restaurantes_nit UNIQUE (nit);
