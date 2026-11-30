package com.br.controllers;

import com.br.services.FuncionarioService;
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
@RequestMapping("/api/funcionarios")
@Tag(name = "Funcionários")
public class FuncionarioController {
    private final FuncionarioService service;

    public FuncionarioController(FuncionarioService service) {
        this.service = service;
    }

    @Operation(summary = "Cadastra funcionário (OPERADOR ou GESTOR)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FuncionarioDTO.Response criar(@Valid @RequestBody FuncionarioDTO.Request dto) {
        return FuncionarioDTO.Response.de(service.criar(dto));
    }

    @Operation(summary = "Lista funcionários")
    @GetMapping
    public List<FuncionarioDTO.Response> listar() {
        return service.listar().stream().map(FuncionarioDTO.Response::de).toList();
    }
}
