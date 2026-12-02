package br.edu.uniesp.encomendas.internal.pedido.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record PagamentoRequest(
        @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal valor,
        @NotBlank @Size(max = 30) String forma) {
}
