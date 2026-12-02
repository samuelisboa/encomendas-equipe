package br.edu.uniesp.encomendas.internal.pedido.entity;

import br.edu.uniesp.encomendas.internal.cliente.entity.ClienteEntity;
import br.edu.uniesp.encomendas.shared.exception.RecursoNaoEncontradoException;
import br.edu.uniesp.encomendas.shared.exception.RegraNegocioException;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Table(name = "pedidos")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PedidoEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private ClienteEntity cliente;
    @Column(nullable = false, length = 500)
    private String descricao;
    @Column(nullable = false, length = 1000)
    private String personalizacao;
    @Column(nullable = false)
    private Integer quantidade;
    @Column(name = "data_entrega", nullable = false)
    private LocalDate dataEntrega;
    @Column(name = "valor_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorTotal;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusPedido status;
    @Column(name = "alteracao_pendente", nullable = false)
    private boolean alteracaoPendente;
    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<MaterialEntity> materiais = new ArrayList<>();
    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<PagamentoEntity> pagamentos = new ArrayList<>();
    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<HistoricoEntity> historico = new ArrayList<>();

    public PedidoEntity(ClienteEntity cliente, String descricao, String personalizacao, Integer quantidade,
                        LocalDate dataEntrega, BigDecimal valorTotal) {
        this.cliente = cliente;
        this.descricao = descricao;
        this.personalizacao = personalizacao;
        this.quantidade = quantidade;
        this.dataEntrega = dataEntrega;
        this.valorTotal = valorTotal;
        this.status = StatusPedido.ORCADO;
        registrar("Pedido orçado.");
    }

    public BigDecimal totalPago() {
        return pagamentos.stream().map(PagamentoEntity::getValor).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal saldo() {
        return valorTotal.subtract(totalPago());
    }

    public void alterar(String personalizacao, Integer quantidade, LocalDate dataEntrega, BigDecimal valorTotal) {
        exigirAberto();
        if (valorTotal.compareTo(totalPago()) < 0) {
            throw new RegraNegocioException("O valor total não pode ser menor que o valor já pago.");
        }
        registrar("Alteração. Antes: " + this.quantidade + " un., entrega " + this.dataEntrega
                + ", valor " + this.valorTotal + ", personalização: " + this.personalizacao);
        this.personalizacao = personalizacao;
        this.quantidade = quantidade;
        this.dataEntrega = dataEntrega;
        this.valorTotal = valorTotal;
        if (status == StatusPedido.EM_PRODUCAO || status == StatusPedido.PRONTO) {
            this.alteracaoPendente = true;
            mudarStatus(StatusPedido.EM_PRODUCAO);
        }
    }

    public void darCienciaDaAlteracao() {
        if (!alteracaoPendente) {
            throw new RegraNegocioException("Não há alteração pendente.");
        }
        this.alteracaoPendente = false;
        registrar("Produção ciente da alteração.");
    }

    public void adicionarMaterial(String nome, String quantidade) {
        exigirAberto();
        materiais.add(new MaterialEntity(this, nome, quantidade));
        registrar("Material necessário: " + nome + " (" + quantidade + ").");
    }

    public void marcarMaterialDisponivel(Long materialId) {
        MaterialEntity material = materiais.stream()
                .filter(m -> m.getId().equals(materialId))
                .findFirst()
                .orElseThrow(() -> new RecursoNaoEncontradoException("Material", materialId));
        material.marcarDisponivel();
        registrar("Material disponível: " + material.getNome() + ".");
    }

    public void registrarPagamento(BigDecimal valor, String forma) {
        if (status == StatusPedido.CANCELADO) {
            throw new RegraNegocioException("Pedido cancelado não recebe pagamento.");
        }
        if (valor.compareTo(saldo()) > 0) {
            throw new RegraNegocioException("Pagamento maior que o saldo de " + saldo() + ".");
        }
        pagamentos.add(new PagamentoEntity(this, valor, forma));
        registrar("Pagamento de " + valor + " (" + forma + ").");
    }

    public void confirmar() {
        exigirStatus(StatusPedido.ORCADO);
        if (totalPago().signum() <= 0) {
            throw new RegraNegocioException("Registre o sinal antes de confirmar o pedido.");
        }
        mudarStatus(StatusPedido.CONFIRMADO);
    }

    public void iniciarProducao() {
        exigirStatus(StatusPedido.CONFIRMADO);
        exigirMateriaisDisponiveis();
        mudarStatus(StatusPedido.EM_PRODUCAO);
    }

    public void concluirProducao() {
        exigirStatus(StatusPedido.EM_PRODUCAO);
        if (alteracaoPendente) {
            throw new RegraNegocioException("A produção precisa dar ciência da alteração antes de concluir.");
        }
        exigirMateriaisDisponiveis();
        mudarStatus(StatusPedido.PRONTO);
    }

    public void entregar() {
        exigirStatus(StatusPedido.PRONTO);
        if (saldo().signum() > 0) {
            throw new RegraNegocioException("Há saldo de " + saldo() + " em aberto. Receba antes de entregar.");
        }
        mudarStatus(StatusPedido.ENTREGUE);
    }

    public void cancelar() {
        exigirAberto();
        this.alteracaoPendente = false;
        mudarStatus(StatusPedido.CANCELADO);
    }

    public boolean ocupaAgenda() {
        return status == StatusPedido.CONFIRMADO || status == StatusPedido.EM_PRODUCAO || status == StatusPedido.PRONTO;
    }

    private void exigirMateriaisDisponiveis() {
        if (materiais.stream().anyMatch(m -> !m.isDisponivel())) {
            throw new RegraNegocioException("Há material pendente de compra para este pedido.");
        }
    }

    private void exigirAberto() {
        if (status == StatusPedido.ENTREGUE || status == StatusPedido.CANCELADO) {
            throw new RegraNegocioException("Pedido " + status + " não pode ser modificado.");
        }
    }

    private void exigirStatus(StatusPedido esperado) {
        if (status != esperado) {
            throw new RegraNegocioException("Operação exige pedido " + esperado + ", mas está " + status + ".");
        }
    }

    private void mudarStatus(StatusPedido novo) {
        registrar("Status: " + status + " -> " + novo);
        this.status = novo;
    }

    private void registrar(String texto) {
        historico.add(new HistoricoEntity(this, texto));
    }
}
