package com.br.controllers;

import com.br.models.enums.StatusPedido;
import com.br.models.pedido.Pedido;
import com.br.services.PedidoService;
import com.br.dtos.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
@Tag(name = "Pedidos", description = "Estórias 5, 6, 7 e 9")
public class PedidoController {
    private static final String FUNC = "X-Funcionario-Id";
    private final PedidoService service;

    public PedidoController(PedidoService service) {
        this.service = service;
    }

    @Operation(summary = "Cria pedido (carrinho vazio, status Pendente)")
    @PostMapping
    public ResponseEntity<PedidoDTO.Response> criar(@Valid @RequestBody PedidoDTO.CriarRequest dto) {
        Pedido p = service.criar(dto);
        URI uri = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(p.getId()).toUri();
        return ResponseEntity.created(uri).body(PedidoDTO.Response.de(p));
    }

    @Operation(summary = "Resumo completo do pedido")
    @GetMapping("/{id}")
    public PedidoDTO.Response buscar(@PathVariable Integer id) {
        return PedidoDTO.Response.de(service.buscar(id));
    }

    @Operation(summary = "Pedidos por status (painel do restaurante)")
    @GetMapping
    public List<PedidoDTO.Response> porStatus(@RequestParam StatusPedido status) {
        return service.listarPorStatus(status).stream().map(PedidoDTO.Response::de).toList();
    }

    @Operation(summary = "Histórico de pedidos do cliente")
    @GetMapping("/cliente/{clienteId}")
    public List<PedidoDTO.Response> doCliente(@PathVariable Integer clienteId) {
        return service.listarPorCliente(clienteId).stream().map(PedidoDTO.Response::de).toList();
    }

    @Operation(summary = "Adiciona item (valida produto ativo e grupos de opção)")
    @PostMapping("/{id}/itens")
    public PedidoDTO.Response adicionarItem(@PathVariable Integer id, @Valid @RequestBody PedidoDTO.ItemRequest dto) {
        return PedidoDTO.Response.de(service.adicionarItem(id, dto));
    }

    @Operation(summary = "Remove item")
    @DeleteMapping("/{id}/itens/{itemId}")
    public PedidoDTO.Response removerItem(@PathVariable Integer id, @PathVariable Integer itemId) {
        return PedidoDTO.Response.de(service.removerItem(id, itemId));
    }

    @Operation(summary = "Altera entrega/retirada e endereço (recalcula taxa e total)")
    @PutMapping("/{id}/entrega")
    public PedidoDTO.Response entrega(@PathVariable Integer id, @Valid @RequestBody PedidoDTO.EntregaRequest dto) {
        return PedidoDTO.Response.de(service.alterarEntrega(id, dto));
    }

    @Operation(summary = "Aplica cupom")
    @PutMapping("/{id}/cupom")
    public PedidoDTO.Response cupom(@PathVariable Integer id, @Valid @RequestBody PedidoDTO.CupomRequest dto) {
        return PedidoDTO.Response.de(service.aplicarCupom(id, dto.codigo()));
    }

    @Operation(summary = "Remove cupom")
    @DeleteMapping("/{id}/cupom")
    public PedidoDTO.Response removerCupom(@PathVariable Integer id) {
        return PedidoDTO.Response.de(service.removerCupom(id));
    }

    @Operation(summary = "Restaurante atualiza o status (fluxo validado; cancelamento exige motivo)")
    @PatchMapping("/{id}/status")
    public PedidoDTO.Response status(@RequestHeader(FUNC) Integer funcionarioId, @PathVariable Integer id,
                                     @Valid @RequestBody PedidoDTO.StatusRequest dto) {
        return PedidoDTO.Response.de(service.atualizarStatus(id, funcionarioId, dto));
    }

    @Operation(summary = "Cliente cancela (somente enquanto Pendente)")
    @PostMapping("/{id}/cancelar")
    public PedidoDTO.Response cancelarCliente(@PathVariable Integer id,
                                              @Valid @RequestBody PedidoDTO.CancelamentoClienteRequest dto) {
        return PedidoDTO.Response.de(service.cancelarPeloCliente(id, dto.clienteId()));
    }

    @Operation(summary = "Linha do tempo de status")
    @GetMapping("/{id}/historico")
    public List<PedidoDTO.HistoricoResponse> historico(@PathVariable Integer id) {
        return service.historico(id).stream().map(PedidoDTO.HistoricoResponse::de).toList();
    }

    @Operation(summary = "Pedidos em preparo acima do SLA")
    @GetMapping("/fora-do-sla")
    public List<PedidoDTO.Response> foraDoSla() {
        return service.pedidosForaDoSla().stream().map(PedidoDTO.Response::de).toList();
    }

    @Operation(summary = "Relatório: pedidos e faturamento por status (agregação)")
    @GetMapping("/relatorio/por-status")
    public List<RelatorioDTO.PorStatus> porStatusRelatorio() {
        return service.resumoPorStatus();
    }

    @Operation(summary = "Relatório: produtos mais vendidos (agregação)")
    @GetMapping("/relatorio/mais-vendidos")
    public List<RelatorioDTO.ProdutoVendido> maisVendidos() {
        return service.maisVendidos();
    }
}
