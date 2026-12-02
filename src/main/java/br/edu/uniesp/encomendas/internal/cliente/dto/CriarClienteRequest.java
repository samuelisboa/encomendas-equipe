package br.edu.uniesp.encomendas.internal.cliente.dto;

import jakarta.validation.constraints.*;

public record CriarClienteRequest(
        @NotBlank(message = "O nome é obrigatório") @Size(max = 150) String nome,
        @NotBlank(message = "O telefone é obrigatório") @Size(max = 20) String telefone,
        @Email(message = "E-mail inválido") @Size(max = 150) String email) {
}
