package br.edu.uniesp.encomendas.internal.pedido.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record AlterarPedidoRequest(
        @NotBlank(message = "A personalização é obrigatória") @Size(max = 1000) String personalizacao,
        @NotNull @Positive Integer quantidade,
        @NotNull @FutureOrPresent(message = "A entrega não pode ser no passado") LocalDate dataEntrega,
        @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal valorTotal) {
}
