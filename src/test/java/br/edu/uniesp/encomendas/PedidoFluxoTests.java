package br.edu.uniesp.encomendas;

import br.edu.uniesp.encomendas.internal.cliente.dto.CriarClienteRequest;
import br.edu.uniesp.encomendas.internal.cliente.service.ClienteService;
import br.edu.uniesp.encomendas.internal.pedido.dto.*;
import br.edu.uniesp.encomendas.internal.pedido.entity.StatusPedido;
import br.edu.uniesp.encomendas.internal.pedido.service.PedidoService;
import br.edu.uniesp.encomendas.shared.exception.RegraNegocioException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class PedidoFluxoTests {

    @Autowired
    ClienteService clientes;
    @Autowired
    PedidoService pedidos;

    private Long novoPedido(Long clienteId, LocalDate entrega) {
        return pedidos.criar(new CriarPedidoRequest(clienteId, "Caixas", "Nome Ana", 30, entrega,
                new BigDecimal("300.00"))).id();
    }

    private PagamentoRequest pagamento(String valor) {
        return new PagamentoRequest(new BigDecimal(valor), "PIX");
    }

    @Test
    void bloqueiaOsTresProblemasDaSemana() {
        Long cliente = clientes.criar(new CriarClienteRequest("Ana", "83900000001", null)).id();
        LocalDate entrega = LocalDate.now().plusDays(10);
        Long id = novoPedido(cliente, entrega);

        assertThrows(RegraNegocioException.class, () -> pedidos.confirmar(id));
        pedidos.registrarPagamento(id, pagamento("100.00"));
        pedidos.confirmar(id);

        Long material = pedidos.adicionarMaterial(id, new MaterialRequest("Papel", "30 folhas"))
                .materiais().getFirst().id();
        assertEquals(1, pedidos.comprasPendentes().size());
        assertThrows(RegraNegocioException.class, () -> pedidos.iniciarProducao(id));
        pedidos.marcarMaterialDisponivel(id, material);
        pedidos.iniciarProducao(id);

        pedidos.alterar(id, new AlterarPedidoRequest("Nome Bia", 40, entrega, new BigDecimal("400.00")));
        assertThrows(RegraNegocioException.class, () -> pedidos.concluirProducao(id));
        pedidos.darCiencia(id);
        pedidos.concluirProducao(id);

        assertThrows(RegraNegocioException.class, () -> pedidos.entregar(id));
        assertThrows(RegraNegocioException.class, () -> pedidos.registrarPagamento(id, pagamento("300.01")));
        pedidos.registrarPagamento(id, pagamento("300.00"));
        assertEquals(StatusPedido.ENTREGUE, pedidos.entregar(id).status());
    }

    @Test
    void naoConfirmaAlemDaCapacidadeDoDia() {
        Long cliente = clientes.criar(new CriarClienteRequest("Caio", "83900000002", null)).id();
        LocalDate entrega = LocalDate.now().plusDays(30);
        for (int i = 0; i < 5; i++) {
            Long id = novoPedido(cliente, entrega);
            pedidos.registrarPagamento(id, pagamento("50.00"));
            pedidos.confirmar(id);
        }
        Long sexto = novoPedido(cliente, entrega);
        pedidos.registrarPagamento(sexto, pagamento("50.00"));

        assertThrows(RegraNegocioException.class, () -> pedidos.confirmar(sexto));
        assertEquals(0, pedidos.agenda(entrega).vagas());
    }
}
