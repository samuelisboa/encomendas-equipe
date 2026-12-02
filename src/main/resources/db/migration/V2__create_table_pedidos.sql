CREATE TABLE pedidos
(
    id                 BIGSERIAL      NOT NULL,
    cliente_id         BIGINT         NOT NULL,
    descricao          VARCHAR(500)   NOT NULL,
    personalizacao     VARCHAR(1000)  NOT NULL,
    quantidade         INTEGER        NOT NULL,
    data_entrega       DATE           NOT NULL,
    valor_total        NUMERIC(10, 2) NOT NULL,
    status             VARCHAR(20)    NOT NULL,
    alteracao_pendente BOOLEAN        NOT NULL DEFAULT FALSE,

    CONSTRAINT pk_pedidos PRIMARY KEY (id),
    CONSTRAINT fk_pedidos_cliente FOREIGN KEY (cliente_id) REFERENCES clientes (id)
);
