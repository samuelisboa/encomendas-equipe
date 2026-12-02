package br.edu.uniesp.encomendas.internal.pedido.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Table(name = "materiais")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MaterialEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id", nullable = false)
    private PedidoEntity pedido;
    @Column(nullable = false, length = 150)
    private String nome;
    @Column(nullable = false, length = 50)
    private String quantidade;
    @Column(nullable = false)
    private boolean disponivel;

    MaterialEntity(PedidoEntity pedido, String nome, String quantidade) {
        this.pedido = pedido;
        this.nome = nome;
        this.quantidade = quantidade;
    }

    void marcarDisponivel() {
        this.disponivel = true;
    }
}
