package br.edu.uniesp.encomendas.internal.pedido.service;

import br.edu.uniesp.encomendas.internal.cliente.service.ClienteService;
import br.edu.uniesp.encomendas.internal.pedido.dto.*;
import br.edu.uniesp.encomendas.internal.pedido.entity.PedidoEntity;
import br.edu.uniesp.encomendas.internal.pedido.entity.StatusPedido;
import br.edu.uniesp.encomendas.internal.pedido.mapper.PedidoMapper;
import br.edu.uniesp.encomendas.internal.pedido.repository.PedidoRepository;
import br.edu.uniesp.encomendas.shared.exception.RecursoNaoEncontradoException;
import br.edu.uniesp.encomendas.shared.exception.RegraNegocioException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;

@Service
@Transactional
public class PedidoService {

    private static final List<StatusPedido> NA_AGENDA =
            List.of(StatusPedido.CONFIRMADO, StatusPedido.EM_PRODUCAO, StatusPedido.PRONTO);

    private final PedidoRepository pedidoRepository;
    private final ClienteService clienteService;
    private final int capacidadeDiaria;

    public PedidoService(PedidoRepository pedidoRepository, ClienteService clienteService,
                         @Value("${encomendas.capacidade-diaria}") int capacidadeDiaria) {
        this.pedidoRepository = pedidoRepository;
        this.clienteService = clienteService;
        this.capacidadeDiaria = capacidadeDiaria;
    }

    public PedidoResponse criar(CriarPedidoRequest request) {
        PedidoEntity pedido = PedidoMapper.paraEntidade(request,
                clienteService.buscarEntidadePorId(request.clienteId()));
        return PedidoMapper.paraResposta(pedidoRepository.save(pedido));
    }

    @Transactional(readOnly = true)
    public PedidoResponse buscarPorId(Long id) {
        return PedidoMapper.paraResposta(buscarEntidadePorId(id));
    }

    @Transactional(readOnly = true)
    public Page<PedidoResumoResponse> listar(StatusPedido status, Pageable pageable) {
        Page<PedidoEntity> pagina = status == null
                ? pedidoRepository.findAll(pageable)
                : pedidoRepository.findByStatus(status, pageable);
        return pagina.map(PedidoMapper::paraResumo);
    }

    public PedidoResponse alterar(Long id, AlterarPedidoRequest request) {
        return executar(id, pedido -> {
            if (pedido.ocupaAgenda() && !request.dataEntrega().equals(pedido.getDataEntrega())) {
                exigirVaga(request.dataEntrega(), id);
            }
            pedido.alterar(request.personalizacao(), request.quantidade(),
                    request.dataEntrega(), request.valorTotal());
        });
    }

    public PedidoResponse confirmar(Long id) {
        return executar(id, pedido -> {
            exigirVaga(pedido.getDataEntrega(), id);
            pedido.confirmar();
        });
    }

    public PedidoResponse adicionarMaterial(Long id, MaterialRequest request) {
        return executar(id, p -> p.adicionarMaterial(request.nome(), request.quantidade()));
    }

    public PedidoResponse marcarMaterialDisponivel(Long id, Long materialId) {
        return executar(id, p -> p.marcarMaterialDisponivel(materialId));
    }

    public PedidoResponse registrarPagamento(Long id, PagamentoRequest request) {
        return executar(id, p -> p.registrarPagamento(request.valor(), request.forma()));
    }

    public PedidoResponse darCiencia(Long id) {
        return executar(id, PedidoEntity::darCienciaDaAlteracao);
    }

    public PedidoResponse iniciarProducao(Long id) {
        return executar(id, PedidoEntity::iniciarProducao);
    }

    public PedidoResponse concluirProducao(Long id) {
        return executar(id, PedidoEntity::concluirProducao);
    }

    public PedidoResponse entregar(Long id) {
        return executar(id, PedidoEntity::entregar);
    }

    public PedidoResponse cancelar(Long id) {
        return executar(id, PedidoEntity::cancelar);
    }

    @Transactional(readOnly = true)
    public List<CompraPendenteResponse> comprasPendentes() {
        return pedidoRepository.findByStatusInOrderByDataEntrega(
                        List.of(StatusPedido.CONFIRMADO, StatusPedido.EM_PRODUCAO)).stream()
                .flatMap(p -> p.getMateriais().stream()
                        .filter(m -> !m.isDisponivel())
                        .map(m -> new CompraPendenteResponse(p.getId(), m.getId(), m.getNome(),
                                m.getQuantidade(), p.getDataEntrega())))
                .toList();
    }

    @Transactional(readOnly = true)
    public AgendaResponse agenda(LocalDate data) {
        long total = pedidoRepository.countByDataEntregaAndStatusIn(data, NA_AGENDA);
        return new AgendaResponse(data, total, capacidadeDiaria, Math.max(0, capacidadeDiaria - total));
    }

    private void exigirVaga(LocalDate data, Long pedidoId) {
        if (pedidoRepository.countByDataEntregaAndStatusInAndIdNot(data, NA_AGENDA, pedidoId) >= capacidadeDiaria) {
            throw new RegraNegocioException("Agenda cheia em " + data + ". Combine outra data com o cliente.");
        }
    }

    private PedidoResponse executar(Long id, Consumer<PedidoEntity> acao) {
        PedidoEntity pedido = buscarEntidadePorId(id);
        acao.accept(pedido);
        pedidoRepository.flush();
        return PedidoMapper.paraResposta(pedido);
    }

    private PedidoEntity buscarEntidadePorId(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido", id));
    }
}
