package br.edu.uniesp.encomendas.internal.cliente.repository;

import br.edu.uniesp.encomendas.internal.cliente.entity.ClienteEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepository extends JpaRepository<ClienteEntity, Long> {
    boolean existsByTelefone(String telefone);
}
