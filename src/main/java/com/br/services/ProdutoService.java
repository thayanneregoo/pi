package com.br.services;

import com.br.dtos.ProdutoDTO;
import com.br.exceptions.RecursoNaoEncontradoException;
import com.br.exceptions.RegraNegocioException;
import com.br.models.enums.StatusProduto;
import com.br.models.pessoa.Funcionario;
import com.br.models.produto.GrupoOpcao;
import com.br.models.produto.HistoricoProduto;
import com.br.models.produto.Opcao;
import com.br.models.produto.Produto;
import com.br.repositories.GrupoOpcaoRepository;
import com.br.repositories.HistoricoProdutoRepository;
import com.br.repositories.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProdutoService {

    private final ProdutoRepository repository;
    private final GrupoOpcaoRepository grupoRepository;
    private final HistoricoProdutoRepository historicoRepository;
    private final FuncionarioService funcionarioService;

    public ProdutoService(ProdutoRepository repository, GrupoOpcaoRepository grupoRepository,
                          HistoricoProdutoRepository historicoRepository, FuncionarioService funcionarioService) {
        this.repository = repository;
        this.grupoRepository = grupoRepository;
        this.historicoRepository = historicoRepository;
        this.funcionarioService = funcionarioService;
    }

    @Transactional
    public Produto criar(Integer funcionarioId, ProdutoDTO.Request dto) {
        funcionarioService.exigirGestor(funcionarioId);
        Produto p = new Produto();
        preencher(p, dto);
        p.setStatus(StatusProduto.ATIVO);
        return repository.save(p);
    }

    @Transactional
    public Produto editar(Integer funcionarioId, Integer id, ProdutoDTO.Request dto) {
        Funcionario f = funcionarioService.exigirGestor(funcionarioId);
        Produto p = buscar(id);
        if (p.getPreco().compareTo(dto.preco()) != 0) {
            historicoRepository.save(new HistoricoProduto(p, f, "PRECO",
                    p.getPreco().toPlainString(), dto.preco().toPlainString()));
        }
        preencher(p, dto);
        return repository.save(p);
    }

    @Transactional
    public Produto alterarStatus(Integer funcionarioId, Integer id, StatusProduto novo) {
        Funcionario f = funcionarioService.exigirGestor(funcionarioId);
        Produto p = buscar(id);
        if (p.getStatus() != novo) {
            historicoRepository.save(new HistoricoProduto(p, f, "STATUS", p.getStatus().name(), novo.name()));
            p.setStatus(novo);
        }
        return repository.save(p);
    }

    private void preencher(Produto p, ProdutoDTO.Request dto) {
        p.setNome(dto.nome().trim());
        p.setDescricao(dto.descricao());
        p.setPreco(dto.preco());
        p.setCategoria(dto.categoria().trim());
        p.setFotoUrl(dto.fotoUrl());
    }

    @Transactional(readOnly = true)
    public Produto buscar(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto " + id + " não encontrado."));
    }

    /** Cardápio: filtro por categoria e, opcionalmente, apenas produtos ativos. */
    @Transactional(readOnly = true)
    public List<Produto> listar(String categoria, boolean somenteAtivos) {
        boolean temCategoria = categoria != null && !categoria.isBlank();
        if (temCategoria && somenteAtivos) {
            return repository.findByCategoriaIgnoreCaseAndStatus(categoria, StatusProduto.ATIVO);
        }
        if (temCategoria) {
            return repository.findByCategoriaIgnoreCase(categoria);
        }
        return somenteAtivos ? repository.findByStatus(StatusProduto.ATIVO) : repository.findAll();
    }

    @Transactional(readOnly = true)
    public List<HistoricoProduto> historico(Integer produtoId) {
        buscar(produtoId);
        return historicoRepository.findByProdutoIdOrderByDataHoraDesc(produtoId);
    }

    // ---------- Grupos de opção (Estória 4) ----------

    @Transactional
    public GrupoOpcao criarGrupo(Integer funcionarioId, Integer produtoId, ProdutoDTO.GrupoRequest dto) {
        funcionarioService.exigirGestor(funcionarioId);
        Produto p = buscar(produtoId);
        if (dto.minSelecoes() > dto.maxSelecoes()) {
            throw new RegraNegocioException("minSelecoes não pode ser maior que maxSelecoes.");
        }
        if (dto.obrigatorio() && dto.minSelecoes() < 1) {
            throw new RegraNegocioException("Grupo obrigatório deve ter minSelecoes de pelo menos 1.");
        }
        if (dto.maxSelecoes() > dto.opcoes().size()) {
            throw new RegraNegocioException("maxSelecoes não pode ser maior que a quantidade de opções do grupo.");
        }
        GrupoOpcao g = new GrupoOpcao();
        g.setProduto(p);
        g.setNome(dto.nome());
        g.setObrigatorio(dto.obrigatorio());
        g.setMinSelecoes(dto.minSelecoes());
        g.setMaxSelecoes(dto.maxSelecoes());
        for (ProdutoDTO.OpcaoRequest o : dto.opcoes()) {
            g.adicionarOpcao(new Opcao(o.nome(),
                    o.precoAdicional() == null ? BigDecimal.ZERO : o.precoAdicional()));
        }
        return grupoRepository.save(g);
    }

    @Transactional(readOnly = true)
    public List<GrupoOpcao> listarGrupos(Integer produtoId) {
        buscar(produtoId);
        return grupoRepository.findByProdutoId(produtoId);
    }
}
