package com.br.controllers;

import com.br.services.AvaliacaoService;
import com.br.services.PagamentoService;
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
@RequestMapping("/api")
@Tag(name = "Pagamento e Avaliação", description = "Estórias 8 e 10")
public class PagamentoController {
    private final PagamentoService service;
    private final AvaliacaoService avaliacaoService;

    public PagamentoController(PagamentoService service, AvaliacaoService avaliacaoService) {
        this.service = service;
        this.avaliacaoService = avaliacaoService;
    }

    @Operation(summary = "Inicia pagamento do pedido (PIX ou CARTAO) - gera id da transação do gateway")
    @PostMapping("/pedidos/{id}/pagamentos")
    @ResponseStatus(HttpStatus.CREATED)
    public PagamentoDTO.Response pagar(@PathVariable Integer id, @Valid @RequestBody PagamentoDTO.Request dto) {
        return PagamentoDTO.Response.de(service.iniciar(id, dto));
    }

    @Operation(summary = "Pagamentos do pedido")
    @GetMapping("/pedidos/{id}/pagamentos")
    public List<PagamentoDTO.Response> listar(@PathVariable Integer id) {
        return service.listarPorPedido(id).stream().map(PagamentoDTO.Response::de).toList();
    }

    @Operation(summary = "Webhook do gateway (idempotente)")
    @PostMapping("/pagamentos/webhook")
    public PagamentoDTO.Response webhook(@Valid @RequestBody PagamentoDTO.Webhook dto) {
        return PagamentoDTO.Response.de(service.processarWebhook(dto));
    }

    @Operation(summary = "Cliente avalia pedido Entregue (uma por pedido)")
    @PostMapping("/pedidos/{id}/avaliacao")
    @ResponseStatus(HttpStatus.CREATED)
    public AvaliacaoDTO.Response avaliar(@PathVariable Integer id, @Valid @RequestBody AvaliacaoDTO.Request dto) {
        return AvaliacaoDTO.Response.de(avaliacaoService.avaliar(id, dto));
    }

    @Operation(summary = "Busca avaliação do pedido")
    @GetMapping("/pedidos/{id}/avaliacao")
    public AvaliacaoDTO.Response buscarAvaliacao(@PathVariable Integer id) {
        return AvaliacaoDTO.Response.de(avaliacaoService.buscar(id));
    }

    @Operation(summary = "Restaurante responde publicamente à avaliação")
    @PutMapping("/pedidos/{id}/avaliacao/resposta")
    public AvaliacaoDTO.Response responder(@RequestHeader("X-Funcionario-Id") Integer funcionarioId,
                                           @PathVariable Integer id,
                                           @Valid @RequestBody AvaliacaoDTO.RespostaRequest dto) {
        return AvaliacaoDTO.Response.de(avaliacaoService.responder(id, funcionarioId, dto.resposta()));
    }

    @Operation(summary = "Histórico de avaliações do restaurante")
    @GetMapping("/avaliacoes")
    public List<AvaliacaoDTO.Response> avaliacoes() {
        return avaliacaoService.listar().stream().map(AvaliacaoDTO.Response::de).toList();
    }
}
