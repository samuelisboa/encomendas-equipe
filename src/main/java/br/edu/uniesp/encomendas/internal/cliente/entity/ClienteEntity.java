package br.edu.uniesp.encomendas.internal.cliente.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Table(name = "clientes")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ClienteEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 150)
    private String nome;
    @Column(nullable = false, length = 20, unique = true)
    private String telefone;
    @Column(length = 150)
    private String email;

    public ClienteEntity(String nome, String telefone, String email) {
        this.nome = nome;
        this.telefone = telefone;
        this.email = email;
    }
}
