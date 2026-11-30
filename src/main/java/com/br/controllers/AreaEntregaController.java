package com.br.controllers;

import com.br.models.pessoa.AreaEntrega;
import com.br.services.AreaEntregaService;
import com.br.services.CupomService;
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
@Tag(name = "Área de entrega e Cupons")
public class AreaEntregaController {
    private final AreaEntregaService service;
    private final CupomService cupomService;

    public AreaEntregaController(AreaEntregaService service, CupomService cupomService) {
        this.service = service;
        this.cupomService = cupomService;
    }

    private AreaEntrega converter(AreaEntregaDTO.Request d) {
        return new AreaEntrega(d.bairro().trim(), d.taxaEntrega(), d.pedidoMinimo());
    }

    @Operation(summary = "Cadastra bairro atendido com taxa e pedido mínimo")
    @PostMapping("/areas-entrega")
    @ResponseStatus(HttpStatus.CREATED)
    public AreaEntregaDTO.Response criarArea(@Valid @RequestBody AreaEntregaDTO.Request dto) {
        return AreaEntregaDTO.Response.de(service.inserir(converter(dto)));
    }

    @GetMapping("/areas-entrega")
    @Operation(summary = "Lista áreas de entrega")
    public List<AreaEntregaDTO.Response> listarAreas() {
        return service.listarTodos().stream().map(AreaEntregaDTO.Response::de).toList();
    }

    @PutMapping("/areas-entrega/{id}")
    @Operation(summary = "Atualiza taxa/pedido mínimo")
    public AreaEntregaDTO.Response editarArea(@PathVariable Integer id, @Valid @RequestBody AreaEntregaDTO.Request dto) {
        return AreaEntregaDTO.Response.de(service.editar(id, converter(dto)));
    }

    @DeleteMapping("/areas-entrega/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Remove área de entrega")
    public void deletarArea(@PathVariable Integer id) {
        service.deletar(id);
    }

    @Operation(summary = "Cria cupom de desconto percentual")
    @PostMapping("/cupons")
    @ResponseStatus(HttpStatus.CREATED)
    public CupomDTO.Response criarCupom(@Valid @RequestBody CupomDTO.Request dto) {
        return CupomDTO.Response.de(cupomService.criar(dto));
    }

    @GetMapping("/cupons")
    @Operation(summary = "Lista cupons")
    public List<CupomDTO.Response> listarCupons() {
        return cupomService.listar().stream().map(CupomDTO.Response::de).toList();
    }

    @PatchMapping("/cupons/{id}/ativo/{ativo}")
    @Operation(summary = "Ativa/desativa cupom")
    public CupomDTO.Response alterarCupom(@PathVariable Integer id, @PathVariable boolean ativo) {
        return CupomDTO.Response.de(cupomService.alterarAtivo(id, ativo));
    }
}
