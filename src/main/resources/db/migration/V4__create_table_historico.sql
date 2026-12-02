CREATE TABLE historico
(
    id        BIGSERIAL     NOT NULL,
    pedido_id BIGINT        NOT NULL,
    descricao VARCHAR(2000) NOT NULL,
    data      TIMESTAMP     NOT NULL,

    CONSTRAINT pk_historico PRIMARY KEY (id),
    CONSTRAINT fk_historico_pedido FOREIGN KEY (pedido_id) REFERENCES pedidos (id)
);
