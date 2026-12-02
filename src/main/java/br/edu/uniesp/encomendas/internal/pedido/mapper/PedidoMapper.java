package br.edu.uniesp.encomendas.internal.pedido.mapper;

import br.edu.uniesp.encomendas.internal.cliente.entity.ClienteEntity;
import br.edu.uniesp.encomendas.internal.pedido.dto.CriarPedidoRequest;
import br.edu.uniesp.encomendas.internal.pedido.dto.PedidoResponse;
import br.edu.uniesp.encomendas.internal.pedido.dto.PedidoResumoResponse;
import br.edu.uniesp.encomendas.internal.pedido.entity.PedidoEntity;

public final class PedidoMapper {

    private PedidoMapper() {
    }

    public static PedidoEntity paraEntidade(CriarPedidoRequest request, ClienteEntity cliente) {
        return new PedidoEntity(cliente, request.descricao(), request.personalizacao(),
                request.quantidade(), request.dataEntrega(), request.valorTotal());
    }

    public static PedidoResumoResponse paraResumo(PedidoEntity p) {
        return new PedidoResumoResponse(p.getId(), p.getCliente().getNome(), p.getDescricao(),
                p.getDataEntrega(), p.getStatus(), p.saldo(), p.isAlteracaoPendente());
    }

    public static PedidoResponse paraResposta(PedidoEntity p) {
        return new PedidoResponse(p.getId(), p.getCliente().getId(), p.getCliente().getNome(),
                p.getDescricao(), p.getPersonalizacao(), p.getQuantidade(), p.getDataEntrega(),
                p.getStatus(), p.isAlteracaoPendente(), p.getValorTotal(), p.totalPago(), p.saldo(),
                p.getMateriais().stream()
                        .map(m -> new PedidoResponse.Material(m.getId(), m.getNome(), m.getQuantidade(), m.isDisponivel()))
                        .toList(),
                p.getHistorico().stream()
                        .map(h -> new PedidoResponse.Evento(h.getData(), h.getDescricao()))
                        .toList());
    }
}
