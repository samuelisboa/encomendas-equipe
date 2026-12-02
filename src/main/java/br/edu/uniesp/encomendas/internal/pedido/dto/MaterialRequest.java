package br.edu.uniesp.encomendas.internal.pedido.dto;

import jakarta.validation.constraints.*;

public record MaterialRequest(
        @NotBlank @Size(max = 150) String nome,
        @NotBlank @Size(max = 50) String quantidade) {
}
