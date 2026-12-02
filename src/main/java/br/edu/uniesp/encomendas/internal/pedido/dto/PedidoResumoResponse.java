package br.edu.uniesp.encomendas.internal.pedido.dto;

import br.edu.uniesp.encomendas.internal.pedido.entity.StatusPedido;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PedidoResumoResponse(
        Long id, String clienteNome, String descricao, LocalDate dataEntrega,
        StatusPedido status, BigDecimal saldo, boolean alteracaoPendente) {
}
