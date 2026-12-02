CREATE TABLE pagamentos
(
    id        BIGSERIAL      NOT NULL,
    pedido_id BIGINT         NOT NULL,
    valor     NUMERIC(10, 2) NOT NULL,
    forma     VARCHAR(30)    NOT NULL,
    data      TIMESTAMP      NOT NULL,

    CONSTRAINT pk_pagamentos PRIMARY KEY (id),
    CONSTRAINT fk_pagamentos_pedido FOREIGN KEY (pedido_id) REFERENCES pedidos (id)
);
