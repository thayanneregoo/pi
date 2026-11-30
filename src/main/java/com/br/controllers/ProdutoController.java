package com.br.controllers;

import com.br.models.produto.Produto;
import com.br.services.ProdutoService;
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
@RequestMapping("/api/produtos")
@Tag(name = "Cardápio", description = "Estórias 3 e 4. Escrita exige o cabeçalho X-Funcionario-Id de um GESTOR.")
public class ProdutoController {
    private static final String FUNC = "X-Funcionario-Id";
    private final ProdutoService service;

    public ProdutoController(ProdutoService service) {
        this.service = service;
    }

    @Operation(summary = "Cadastra produto (somente gestor)")
    @PostMapping
    public ResponseEntity<ProdutoDTO.Response> criar(@RequestHeader(FUNC) Integer funcionarioId,
                                                     @Valid @RequestBody ProdutoDTO.Request dto) {
        Produto p = service.criar(funcionarioId, dto);
        URI uri = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(p.getId()).toUri();
        return ResponseEntity.created(uri).body(ProdutoDTO.Response.de(p));
    }

    @Operation(summary = "Cardápio: filtro por categoria e somente ativos")
    @GetMapping
    public List<ProdutoDTO.Response> listar(@RequestParam(required = false) String categoria,
                                            @RequestParam(defaultValue = "false") boolean somenteAtivos) {
        return service.listar(categoria, somenteAtivos).stream().map(ProdutoDTO.Response::de).toList();
    }

    @Operation(summary = "Busca produto")
    @GetMapping("/{id}")
    public ProdutoDTO.Response buscar(@PathVariable Integer id) {
        return ProdutoDTO.Response.de(service.buscar(id));
    }

    @Operation(summary = "Edita produto (somente gestor; alteração de preço é auditada)")
    @PutMapping("/{id}")
    public ProdutoDTO.Response editar(@RequestHeader(FUNC) Integer funcionarioId, @PathVariable Integer id,
                                      @Valid @RequestBody ProdutoDTO.Request dto) {
        return ProdutoDTO.Response.de(service.editar(funcionarioId, id, dto));
    }

    @Operation(summary = "Ativa ou pausa produto (somente gestor)")
    @PatchMapping("/{id}/status")
    public ProdutoDTO.Response status(@RequestHeader(FUNC) Integer funcionarioId, @PathVariable Integer id,
                                      @Valid @RequestBody ProdutoDTO.StatusRequest dto) {
        return ProdutoDTO.Response.de(service.alterarStatus(funcionarioId, id, dto.status()));
    }

    @Operation(summary = "Histórico de alterações de preço/status")
    @GetMapping("/{id}/historico")
    public List<ProdutoDTO.HistoricoResponse> historico(@PathVariable Integer id) {
        return service.historico(id).stream().map(ProdutoDTO.HistoricoResponse::de).toList();
    }

    @Operation(summary = "Cria grupo de opção (variação/adicional) com suas opções")
    @PostMapping("/{id}/grupos")
    @ResponseStatus(HttpStatus.CREATED)
    public ProdutoDTO.GrupoResponse criarGrupo(@RequestHeader(FUNC) Integer funcionarioId, @PathVariable Integer id,
                                               @Valid @RequestBody ProdutoDTO.GrupoRequest dto) {
        return ProdutoDTO.GrupoResponse.de(service.criarGrupo(funcionarioId, id, dto));
    }

    @Operation(summary = "Lista grupos de opção do produto")
    @GetMapping("/{id}/grupos")
    public List<ProdutoDTO.GrupoResponse> listarGrupos(@PathVariable Integer id) {
        return service.listarGrupos(id).stream().map(ProdutoDTO.GrupoResponse::de).toList();
    }
}
