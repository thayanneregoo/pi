package com.br.services;

import com.br.dtos.AvaliacaoDTO;
import com.br.exceptions.ConflitoException;
import com.br.exceptions.RecursoNaoEncontradoException;
import com.br.exceptions.RegraNegocioException;
import com.br.models.enums.StatusPedido;
import com.br.models.pedido.Avaliacao;
import com.br.models.pedido.Pedido;
import com.br.repositories.AvaliacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AvaliacaoService {

    private final AvaliacaoRepository repository;
    private final PedidoService pedidoService;
    private final FuncionarioService funcionarioService;

    public AvaliacaoService(AvaliacaoRepository repository, PedidoService pedidoService,
                            FuncionarioService funcionarioService) {
        this.repository = repository;
        this.pedidoService = pedidoService;
        this.funcionarioService = funcionarioService;
    }

    @Transactional
    public Avaliacao avaliar(Integer pedidoId, AvaliacaoDTO.Request dto) {
        Pedido p = pedidoService.buscar(pedidoId);
        if (p.getStatus() != StatusPedido.ENTREGUE) {
            throw new RegraNegocioException("O pedido só pode ser avaliado depois de Entregue.");
        }
        if (repository.existsByPedidoId(pedidoId)) {
            throw new ConflitoException("Este pedido já foi avaliado.");
        }
        return repository.save(new Avaliacao(p, dto.nota(), dto.comentario()));
    }

    @Transactional
    public Avaliacao responder(Integer pedidoId, Integer funcionarioId, String resposta) {
        funcionarioService.buscar(funcionarioId);
        Avaliacao a = repository.findByPedidoId(pedidoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Avaliação do pedido " + pedidoId + " não encontrada."));
        a.setRespostaRestaurante(resposta);
        return repository.save(a);
    }

    @Transactional(readOnly = true)
    public Avaliacao buscar(Integer pedidoId) {
        return repository.findByPedidoId(pedidoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Avaliação do pedido " + pedidoId + " não encontrada."));
    }

    @Transactional(readOnly = true)
    public List<Avaliacao> listar() {
        return repository.findAll();
    }
}
