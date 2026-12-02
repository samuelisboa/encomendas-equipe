package br.edu.uniesp.encomendas.internal.pedido.dto;

import br.edu.uniesp.encomendas.internal.pedido.entity.StatusPedido;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponse(
        Long id, Long clienteId, String clienteNome, String descricao, String personalizacao,
        Integer quantidade, LocalDate dataEntrega, StatusPedido status, boolean alteracaoPendente,
        BigDecimal valorTotal, BigDecimal totalPago, BigDecimal saldo,
        List<Material> materiais, List<Evento> historico) {

    public record Material(Long id, String nome, String quantidade, boolean disponivel) {
    }

    public record Evento(LocalDateTime data, String descricao) {
    }
}
