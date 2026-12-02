package br.edu.uniesp.encomendas.internal.pedido.dto;

import java.time.LocalDate;

public record CompraPendenteResponse(
        Long pedidoId, Long materialId, String material, String quantidade, LocalDate dataEntrega) {
}
