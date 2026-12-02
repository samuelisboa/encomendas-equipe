package br.edu.uniesp.encomendas.internal.cliente.mapper;

import br.edu.uniesp.encomendas.internal.cliente.dto.ClienteResponse;
import br.edu.uniesp.encomendas.internal.cliente.dto.CriarClienteRequest;
import br.edu.uniesp.encomendas.internal.cliente.entity.ClienteEntity;

public final class ClienteMapper {

    private ClienteMapper() {
    }

    public static ClienteEntity paraEntidade(CriarClienteRequest request) {
        return new ClienteEntity(request.nome(), request.telefone(), request.email());
    }

    public static ClienteResponse paraResposta(ClienteEntity cliente) {
        return new ClienteResponse(cliente.getId(), cliente.getNome(), cliente.getTelefone(), cliente.getEmail());
    }
}
