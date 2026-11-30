package com.br.controllers;

import com.br.models.pessoa.Cliente;
import com.br.services.ClienteService;
import com.br.services.EnderecoService;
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
@RequestMapping("/api/clientes")
@Tag(name = "Clientes e Endereços", description = "Estórias 1 e 2")
public class ClienteController {
    private final ClienteService service;
    private final EnderecoService enderecoService;

    public ClienteController(ClienteService service, EnderecoService enderecoService) {
        this.service = service;
        this.enderecoService = enderecoService;
    }

    private Cliente converter(ClienteDTO.Request dto) {
        return new Cliente(dto.nome().trim(), dto.telefone(), dto.email());
    }

    @Operation(summary = "Cadastro mínimo (guest checkout): nome e telefone")
    @PostMapping
    public ResponseEntity<ClienteDTO.Response> criar(@Valid @RequestBody ClienteDTO.Request dto) {
        Cliente c = service.inserir(converter(dto));
        URI uri = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(c.getId()).toUri();
        return ResponseEntity.created(uri).body(ClienteDTO.Response.de(c));
    }

    @Operation(summary = "Lista clientes")
    @GetMapping
    public List<ClienteDTO.Response> listar() {
        return service.listarTodos().stream().map(ClienteDTO.Response::de).toList();
    }

    @Operation(summary = "Busca cliente")
    @GetMapping("/{id}")
    public ClienteDTO.Response buscar(@PathVariable Integer id) {
        return ClienteDTO.Response.de(service.buscar(id));
    }

    @Operation(summary = "Completa/atualiza cadastro (e-mail, nome, telefone)")
    @PutMapping("/{id}")
    public ClienteDTO.Response editar(@PathVariable Integer id, @Valid @RequestBody ClienteDTO.Request dto) {
        return ClienteDTO.Response.de(service.editar(id, converter(dto)));
    }

    @Operation(summary = "Exclusão/anonimização de dados a pedido do titular (LGPD)")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletar(@PathVariable Integer id) {
        service.deletar(id);
    }

    @Operation(summary = "Solicita código OTP para verificar o telefone")
    @PostMapping("/{id}/otp")
    public ClienteDTO.OtpResponse solicitarOtp(@PathVariable Integer id) {
        return service.solicitarOtp(id);
    }

    @Operation(summary = "Confirma o código OTP")
    @PostMapping("/{id}/otp/verificar")
    public ClienteDTO.Response verificarOtp(@PathVariable Integer id, @Valid @RequestBody ClienteDTO.OtpRequest dto) {
        return service.verificarOtp(id, dto.codigo());
    }

    // ----- Endereços -----

    @Operation(summary = "Cadastra endereço (fora da área fica indisponível para entrega)")
    @PostMapping("/{id}/enderecos")
    @ResponseStatus(HttpStatus.CREATED)
    public EnderecoDTO.Response criarEndereco(@PathVariable Integer id, @Valid @RequestBody EnderecoDTO.Request dto) {
        return EnderecoDTO.Response.de(enderecoService.criar(id, dto));
    }

    @Operation(summary = "Lista endereços do cliente")
    @GetMapping("/{id}/enderecos")
    public List<EnderecoDTO.Response> listarEnderecos(@PathVariable Integer id) {
        return enderecoService.listar(id).stream().map(EnderecoDTO.Response::de).toList();
    }

    @Operation(summary = "Atualiza endereço")
    @PutMapping("/{id}/enderecos/{enderecoId}")
    public EnderecoDTO.Response editarEndereco(@PathVariable Integer id, @PathVariable Integer enderecoId,
                                               @Valid @RequestBody EnderecoDTO.Request dto) {
        return EnderecoDTO.Response.de(enderecoService.editar(id, enderecoId, dto));
    }

    @Operation(summary = "Remove endereço")
    @DeleteMapping("/{id}/enderecos/{enderecoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletarEndereco(@PathVariable Integer id, @PathVariable Integer enderecoId) {
        enderecoService.deletar(id, enderecoId);
    }
}
