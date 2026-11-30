package com.br.services;

import com.br.dtos.EnderecoDTO;
import com.br.exceptions.ConflitoException;
import com.br.exceptions.RecursoNaoEncontradoException;
import com.br.models.pessoa.Endereco;
import com.br.repositories.AreaEntregaRepository;
import com.br.repositories.EnderecoRepository;
import com.br.repositories.PedidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EnderecoService {

    private final EnderecoRepository repository;
    private final AreaEntregaRepository areaRepository;
    private final PedidoRepository pedidoRepository;
    private final ClienteService clienteService;

    public EnderecoService(EnderecoRepository repository, AreaEntregaRepository areaRepository,
                           PedidoRepository pedidoRepository, ClienteService clienteService) {
        this.repository = repository;
        this.areaRepository = areaRepository;
        this.pedidoRepository = pedidoRepository;
        this.clienteService = clienteService;
    }

    /** Bairro fora da área de entrega -> endereço salvo, porém indisponível para entrega (retirada permitida). */
    @Transactional
    public Endereco criar(Integer clienteId, EnderecoDTO.Request dto) {
        Endereco e = new Endereco();
        e.setCliente(clienteService.buscar(clienteId));
        preencher(e, dto);
        return repository.save(e);
    }

    @Transactional
    public Endereco editar(Integer clienteId, Integer enderecoId, EnderecoDTO.Request dto) {
        Endereco e = buscar(clienteId, enderecoId);
        preencher(e, dto);
        return repository.save(e);
    }

    private void preencher(Endereco e, EnderecoDTO.Request dto) {
        e.setRua(dto.rua());
        e.setNumero(dto.numero());
        e.setComplemento(dto.complemento());
        e.setBairro(dto.bairro().trim());
        e.setCep(dto.cep());
        e.setReferencia(dto.referencia());
        e.setLatitude(dto.latitude());
        e.setLongitude(dto.longitude());
        e.setDisponivelEntrega(areaRepository.findByBairroIgnoreCase(e.getBairro()).isPresent());
    }

    @Transactional(readOnly = true)
    public List<Endereco> listar(Integer clienteId) {
        clienteService.buscar(clienteId);
        return repository.findByClienteId(clienteId);
    }

    @Transactional(readOnly = true)
    public Endereco buscar(Integer clienteId, Integer enderecoId) {
        Endereco e = repository.findById(enderecoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Endereço " + enderecoId + " não encontrado."));
        if (!e.getCliente().getId().equals(clienteId)) {
            throw new RecursoNaoEncontradoException("Endereço " + enderecoId + " não pertence ao cliente " + clienteId + ".");
        }
        return e;
    }

    @Transactional
    public void deletar(Integer clienteId, Integer enderecoId) {
        Endereco e = buscar(clienteId, enderecoId);
        if (pedidoRepository.existsByEnderecoId(enderecoId)) {
            throw new ConflitoException("Endereço utilizado em pedidos não pode ser removido.");
        }
        repository.delete(e);
    }
}
