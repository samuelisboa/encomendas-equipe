package br.edu.uniesp.encomendas.internal.pedido.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@Table(name = "historico")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class HistoricoEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id", nullable = false)
    private PedidoEntity pedido;
    @Column(nullable = false, length = 2000)
    private String descricao;
    @Column(nullable = false, updatable = false)
    private LocalDateTime data;

    HistoricoEntity(PedidoEntity pedido, String descricao) {
        this.pedido = pedido;
        this.descricao = descricao;
        this.data = LocalDateTime.now();
    }
}
