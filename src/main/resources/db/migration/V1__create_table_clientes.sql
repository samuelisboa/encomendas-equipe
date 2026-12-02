CREATE TABLE clientes
(
    id       BIGSERIAL    NOT NULL,
    nome     VARCHAR(150) NOT NULL,
    telefone VARCHAR(20)  NOT NULL,
    email    VARCHAR(150),

    CONSTRAINT pk_clientes PRIMARY KEY (id),
    CONSTRAINT uk_clientes_telefone UNIQUE (telefone)
);
