package br.edu.uniesp.encomendas.internal.pedido.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@Table(name = "pagamentos")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PagamentoEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id", nullable = false)
    private PedidoEntity pedido;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;
    @Column(nullable = false, length = 30)
    private String forma;
    @Column(nullable = false, updatable = false)
    private LocalDateTime data;

    PagamentoEntity(PedidoEntity pedido, BigDecimal valor, String forma) {
        this.pedido = pedido;
        this.valor = valor;
        this.forma = forma;
        this.data = LocalDateTime.now();
    }
}
