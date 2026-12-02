package br.edu.uniesp.encomendas.internal.pedido.repository;

import br.edu.uniesp.encomendas.internal.pedido.entity.PedidoEntity;
import br.edu.uniesp.encomendas.internal.pedido.entity.StatusPedido;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface PedidoRepository extends JpaRepository<PedidoEntity, Long> {

    Page<PedidoEntity> findByStatus(StatusPedido status, Pageable pageable);

    List<PedidoEntity> findByStatusInOrderByDataEntrega(Collection<StatusPedido> status);

    long countByDataEntregaAndStatusInAndIdNot(LocalDate dataEntrega, Collection<StatusPedido> status, Long id);

    long countByDataEntregaAndStatusIn(LocalDate dataEntrega, Collection<StatusPedido> status);
}
