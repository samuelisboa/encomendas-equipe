package br.edu.uniesp.encomendas.internal.pedido.controller;

import br.edu.uniesp.encomendas.internal.pedido.dto.*;
import br.edu.uniesp.encomendas.internal.pedido.entity.StatusPedido;
import br.edu.uniesp.encomendas.internal.pedido.service.PedidoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class PedidoController {

    private final PedidoService pedidoService;

    @PostMapping("/pedidos")
    public ResponseEntity<PedidoResponse> criar(@Valid @RequestBody CriarPedidoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pedidoService.criar(request));
    }

    @GetMapping("/pedidos")
    public Page<PedidoResumoResponse> listar(@RequestParam(required = false) StatusPedido status,
                                             @PageableDefault(size = 10, sort = "dataEntrega") Pageable pageable) {
        return pedidoService.listar(status, pageable);
    }

    @GetMapping("/pedidos/{id}")
    public PedidoResponse buscarPorId(@PathVariable Long id) {
        return pedidoService.buscarPorId(id);
    }

    @PutMapping("/pedidos/{id}")
    public PedidoResponse alterar(@PathVariable Long id, @Valid @RequestBody AlterarPedidoRequest request) {
        return pedidoService.alterar(id, request);
    }

    @PostMapping("/pedidos/{id}/materiais")
    public PedidoResponse adicionarMaterial(@PathVariable Long id, @Valid @RequestBody MaterialRequest request) {
        return pedidoService.adicionarMaterial(id, request);
    }

    @PatchMapping("/pedidos/{id}/materiais/{materialId}/disponivel")
    public PedidoResponse materialDisponivel(@PathVariable Long id, @PathVariable Long materialId) {
        return pedidoService.marcarMaterialDisponivel(id, materialId);
    }

    @PostMapping("/pedidos/{id}/pagamentos")
    public PedidoResponse pagar(@PathVariable Long id, @Valid @RequestBody PagamentoRequest request) {
        return pedidoService.registrarPagamento(id, request);
    }

    @PatchMapping("/pedidos/{id}/confirmar")
    public PedidoResponse confirmar(@PathVariable Long id) {
        return pedidoService.confirmar(id);
    }

    @PatchMapping("/pedidos/{id}/iniciar-producao")
    public PedidoResponse iniciarProducao(@PathVariable Long id) {
        return pedidoService.iniciarProducao(id);
    }

    @PatchMapping("/pedidos/{id}/ciencia-alteracao")
    public PedidoResponse darCiencia(@PathVariable Long id) {
        return pedidoService.darCiencia(id);
    }

    @PatchMapping("/pedidos/{id}/concluir")
    public PedidoResponse concluir(@PathVariable Long id) {
        return pedidoService.concluirProducao(id);
    }

    @PatchMapping("/pedidos/{id}/entregar")
    public PedidoResponse entregar(@PathVariable Long id) {
        return pedidoService.entregar(id);
    }

    @PatchMapping("/pedidos/{id}/cancelar")
    public PedidoResponse cancelar(@PathVariable Long id) {
        return pedidoService.cancelar(id);
    }

    @GetMapping("/compras-pendentes")
    public List<CompraPendenteResponse> comprasPendentes() {
        return pedidoService.comprasPendentes();
    }

    @GetMapping("/agenda")
    public AgendaResponse agenda(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        return pedidoService.agenda(data);
    }
}
