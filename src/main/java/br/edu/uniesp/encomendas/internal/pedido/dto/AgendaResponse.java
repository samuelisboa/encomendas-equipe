package br.edu.uniesp.encomendas.internal.pedido.dto;

import java.time.LocalDate;

public record AgendaResponse(LocalDate data, long pedidos, int capacidade, long vagas) {
}
