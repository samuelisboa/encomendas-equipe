CREATE TABLE materiais
(
    id         BIGSERIAL    NOT NULL,
    pedido_id  BIGINT       NOT NULL,
    nome       VARCHAR(150) NOT NULL,
    quantidade VARCHAR(50)  NOT NULL,
    disponivel BOOLEAN      NOT NULL DEFAULT FALSE,

    CONSTRAINT pk_materiais PRIMARY KEY (id),
    CONSTRAINT fk_materiais_pedido FOREIGN KEY (pedido_id) REFERENCES pedidos (id)
);
