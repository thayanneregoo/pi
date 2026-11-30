package com.br.services;

import com.br.dtos.PedidoDTO;
import com.br.dtos.RelatorioDTO;
import com.br.exceptions.RecursoNaoEncontradoException;
import com.br.exceptions.RegraNegocioException;
import com.br.models.enums.StatusPagamento;
import com.br.models.enums.StatusPedido;
import com.br.models.enums.StatusProduto;
import com.br.models.enums.TipoEntrega;
import com.br.models.pagamento.Pagamento;
import com.br.models.pedido.*;
import com.br.models.pessoa.AreaEntrega;
import com.br.models.pessoa.Cliente;
import com.br.models.pessoa.Endereco;
import com.br.models.pessoa.Funcionario;
import com.br.models.produto.GrupoOpcao;
import com.br.models.produto.Opcao;
import com.br.models.produto.Produto;
import com.br.repositories.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class PedidoService {

    private final PedidoRepository repository;
    private final HistoricoStatusPedidoRepository historicoRepository;
    private final PagamentoRepository pagamentoRepository;
    private final AreaEntregaRepository areaRepository;
    private final EnderecoRepository enderecoRepository;
    private final GrupoOpcaoRepository grupoRepository;
    private final OpcaoRepository opcaoRepository;
    private final CupomRepository cupomRepository;
    private final ClienteService clienteService;
    private final ProdutoService produtoService;
    private final FuncionarioService funcionarioService;
    private final NotificacaoService notificacao;
    private final int slaPreparoMinutos;

    public PedidoService(PedidoRepository repository, HistoricoStatusPedidoRepository historicoRepository,
                         PagamentoRepository pagamentoRepository, AreaEntregaRepository areaRepository,
                         EnderecoRepository enderecoRepository, GrupoOpcaoRepository grupoRepository,
                         OpcaoRepository opcaoRepository, CupomRepository cupomRepository,
                         ClienteService clienteService, ProdutoService produtoService,
                         FuncionarioService funcionarioService, NotificacaoService notificacao,
                         @Value("${delivery.sla-preparo-minutos:30}") int slaPreparoMinutos) {
        this.repository = repository;
        this.historicoRepository = historicoRepository;
        this.pagamentoRepository = pagamentoRepository;
        this.areaRepository = areaRepository;
        this.enderecoRepository = enderecoRepository;
        this.grupoRepository = grupoRepository;
        this.opcaoRepository = opcaoRepository;
        this.cupomRepository = cupomRepository;
        this.clienteService = clienteService;
        this.produtoService = produtoService;
        this.funcionarioService = funcionarioService;
        this.notificacao = notificacao;
        this.slaPreparoMinutos = slaPreparoMinutos;
    }

    // ---------------- Estória 5: criar pedido ----------------

    @Transactional
    public Pedido criar(PedidoDTO.CriarRequest dto) {
        Cliente cliente = clienteService.buscar(dto.clienteId());
        if (!cliente.isTelefoneVerificado()) {
            throw new RegraNegocioException("O telefone do cliente precisa ser verificado por OTP antes do pedido.");
        }
        Pedido p = new Pedido();
        p.setCliente(cliente);
        aplicarEntrega(p, dto.tipoEntrega(), dto.enderecoId());
        p.recalcular();
        p = repository.save(p);
        historicoRepository.save(new HistoricoStatusPedido(p, StatusPedido.PENDENTE, null, "Pedido criado"));
        return p;
    }

    @Transactional(readOnly = true)
    public Pedido buscar(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido " + id + " não encontrado."));
    }

    @Transactional(readOnly = true)
    public List<Pedido> listarPorCliente(Integer clienteId) {
        clienteService.buscar(clienteId);
        return repository.findByClienteIdOrderByDataPedidoDesc(clienteId);
    }

    @Transactional(readOnly = true)
    public List<Pedido> listarPorStatus(StatusPedido status) {
        return repository.findByStatusOrderByDataPedidoAsc(status);
    }

    /** Define entrega/retirada e a taxa conforme o bairro (Estórias 5 e 7). */
    private void aplicarEntrega(Pedido p, TipoEntrega tipo, Integer enderecoId) {
        p.setTipoEntrega(tipo);
        if (tipo == TipoEntrega.RETIRADA) {
            p.setEndereco(null);
            p.setTaxaEntrega(BigDecimal.ZERO);
            return;
        }
        if (enderecoId == null) {
            throw new RegraNegocioException("Informe enderecoId para pedidos com entrega.");
        }
        Endereco e = enderecoRepository.findById(enderecoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Endereço " + enderecoId + " não encontrado."));
        if (!e.getCliente().getId().equals(p.getCliente().getId())) {
            throw new RegraNegocioException("O endereço informado não pertence ao cliente do pedido.");
        }
        AreaEntrega area = areaRepository.findByBairroIgnoreCase(e.getBairro())
                .filter(a -> e.isDisponivelEntrega())
                .orElseThrow(() -> new RegraNegocioException(
                        "Endereço fora da área de cobertura: disponível apenas para retirada."));
        p.setEndereco(e);
        p.setTaxaEntrega(area.getTaxaEntrega());
    }

    @Transactional
    public Pedido alterarEntrega(Integer pedidoId, PedidoDTO.EntregaRequest dto) {
        Pedido p = buscarPendente(pedidoId);
        aplicarEntrega(p, dto.tipoEntrega(), dto.enderecoId());
        p.recalcular();
        return repository.save(p);
    }

    private Pedido buscarPendente(Integer pedidoId) {
        Pedido p = buscar(pedidoId);
        if (p.getStatus() != StatusPedido.PENDENTE) {
            throw new RegraNegocioException("O pedido só pode ser alterado enquanto estiver Pendente.");
        }
        return p;
    }

    // ---------------- Estória 6: itens ----------------

    @Transactional
    public Pedido adicionarItem(Integer pedidoId, PedidoDTO.ItemRequest dto) {
        Pedido pedido = buscarPendente(pedidoId);
        if (dto.quantidade() <= 0) {
            throw new RegraNegocioException("A quantidade deve ser maior que zero.");
        }
        Produto produto = produtoService.buscar(dto.produtoId());
        if (produto.getStatus() != StatusProduto.ATIVO) {
            throw new RegraNegocioException("Produto pausado não pode ser adicionado ao carrinho.");
        }

        List<Integer> ids = dto.opcoesIds() == null ? List.of() : dto.opcoesIds().stream().distinct().toList();
        List<Opcao> selecionadas = opcaoRepository.findAllById(ids);
        if (selecionadas.size() != ids.size()) {
            throw new RecursoNaoEncontradoException("Uma ou mais opções informadas não existem.");
        }
        validarSelecoes(produto, selecionadas);

        BigDecimal adicionais = selecionadas.stream().map(Opcao::getPrecoAdicional)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        ItemPedido item = new ItemPedido();
        item.setProduto(produto);
        item.setQuantidade(dto.quantidade());
        item.setObservacao(dto.observacao());
        item.setPrecoUnitario(produto.getPreco().add(adicionais)); // preço congelado
        selecionadas.forEach(o -> item.adicionarOpcao(new ItemOpcao(o)));

        pedido.adicionarItem(item);
        pedido.recalcular();
        return repository.save(pedido);
    }

    /** Valida obrigatoriedade e limites mínimo/máximo de cada grupo de opção do produto. */
    private void validarSelecoes(Produto produto, List<Opcao> selecionadas) {
        for (Opcao o : selecionadas) {
            if (!o.getGrupo().getProduto().getId().equals(produto.getId())) {
                throw new RegraNegocioException("A opção '" + o.getNome() + "' não pertence ao produto " + produto.getNome() + ".");
            }
        }
        for (GrupoOpcao g : grupoRepository.findByProdutoId(produto.getId())) {
            long qtd = selecionadas.stream().filter(o -> o.getGrupo().getId().equals(g.getId())).count();
            if (g.isObrigatorio() || qtd > 0) {
                if (qtd < g.getMinSelecoes() || qtd > g.getMaxSelecoes()) {
                    throw new RegraNegocioException("O grupo '" + g.getNome() + "' exige entre "
                            + g.getMinSelecoes() + " e " + g.getMaxSelecoes() + " seleção(ões).");
                }
            }
        }
    }

    @Transactional
    public Pedido removerItem(Integer pedidoId, Integer itemId) {
        Pedido pedido = buscarPendente(pedidoId);
        boolean removido = pedido.getItens().removeIf(i -> i.getId().equals(itemId));
        if (!removido) {
            throw new RecursoNaoEncontradoException("Item " + itemId + " não encontrado no pedido.");
        }
        pedido.recalcular();
        return repository.save(pedido);
    }

    // ---------------- Estória 7: cupom e total ----------------

    @Transactional
    public Pedido aplicarCupom(Integer pedidoId, String codigo) {
        Pedido pedido = buscarPendente(pedidoId);
        Cupom cupom = cupomRepository.findByCodigoIgnoreCase(codigo)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cupom " + codigo + " não encontrado."));
        if (!cupom.isAtivo()) {
            throw new RegraNegocioException("Cupom inativo.");
        }
        pedido.setCupom(cupom);
        pedido.recalcular();
        return repository.save(pedido);
    }

    @Transactional
    public Pedido removerCupom(Integer pedidoId) {
        Pedido pedido = buscarPendente(pedidoId);
        pedido.setCupom(null);
        pedido.recalcular();
        return repository.save(pedido);
    }

    // ---------------- Estória 9: status ----------------

    @Transactional
    public Pedido atualizarStatus(Integer pedidoId, Integer funcionarioId, PedidoDTO.StatusRequest dto) {
        Funcionario func = funcionarioService.buscar(funcionarioId);
        Pedido p = buscar(pedidoId);
        StatusPedido novo = dto.novoStatus();

        if (novo == StatusPedido.CANCELADO) {
            if (dto.motivo() == null || dto.motivo().isBlank()) {
                throw new RegraNegocioException("O motivo é obrigatório para cancelar o pedido.");
            }
            if (p.getStatus() == StatusPedido.ENTREGUE || p.getStatus() == StatusPedido.CANCELADO) {
                throw new RegraNegocioException("Pedido " + p.getStatus().getDescricao() + " não pode ser cancelado.");
            }
            return cancelar(p, func, dto.motivo());
        }
        if (p.getStatus().proximo() != novo) {
            throw new RegraNegocioException("Transição inválida: " + p.getStatus().getDescricao()
                    + " -> " + novo.getDescricao() + ". Fluxo: Pagamento aprovado → Aceito → Em preparo → "
                    + "Pronto/Saiu para entrega → Entregue.");
        }
        return mudarStatus(p, novo, func, null);
    }

    /** Cliente só pode cancelar enquanto o pedido está Pendente. */
    @Transactional
    public Pedido cancelarPeloCliente(Integer pedidoId, Integer clienteId) {
        Pedido p = buscar(pedidoId);
        if (!p.getCliente().getId().equals(clienteId)) {
            throw new RegraNegocioException("O pedido não pertence ao cliente informado.");
        }
        if (p.getStatus() != StatusPedido.PENDENTE) {
            throw new RegraNegocioException("O cliente só pode cancelar pedidos com status Pendente.");
        }
        return cancelar(p, null, "Cancelado pelo cliente");
    }

    /** Cancelamento automático (ex.: Pix expirado). */
    @Transactional
    public Pedido cancelarPorSistema(Pedido p, String motivo) {
        return cancelar(p, null, motivo);
    }

    private Pedido cancelar(Pedido p, Funcionario func, String motivo) {
        for (Pagamento pg : pagamentoRepository.findByPedidoId(p.getId())) {
            if (pg.getStatusPagamento() == StatusPagamento.APROVADO) {
                pg.setStatusPagamento(StatusPagamento.ESTORNADO);
                pagamentoRepository.save(pg);
            }
        }
        return mudarStatus(p, StatusPedido.CANCELADO, func, motivo);
    }

    /** Persiste a mudança, registra histórico (data/hora/responsável) e notifica o cliente. */
    @Transactional
    public Pedido mudarStatus(Pedido p, StatusPedido novo, Funcionario func, String motivo) {
        p.setStatus(novo);
        Pedido salvo = repository.save(p);
        historicoRepository.save(new HistoricoStatusPedido(salvo, novo, func, motivo));
        notificacao.notificarCliente(salvo.getCliente().getTelefone(),
                "Pedido #" + salvo.getId() + ": " + novo.getDescricao()
                        + (motivo != null ? " (" + motivo + ")" : ""));
        return salvo;
    }

    @Transactional(readOnly = true)
    public List<HistoricoStatusPedido> historico(Integer pedidoId) {
        buscar(pedidoId);
        return historicoRepository.findByPedidoIdOrderByDataAlteracaoAsc(pedidoId);
    }

    // ---------------- SLA de preparo ----------------

    @Transactional(readOnly = true)
    public List<Pedido> pedidosForaDoSla() {
        return historicoRepository.pedidosParadosDesde(StatusPedido.EM_PREPARO,
                LocalDateTime.now().minusMinutes(slaPreparoMinutos));
    }

    /** Verifica a cada minuto e alerta o operador sobre pedidos que estouraram o SLA. */
    @org.springframework.scheduling.annotation.Scheduled(fixedDelay = 60_000)
    @Transactional(readOnly = true)
    public void alertarSla() {
        for (Pedido p : pedidosForaDoSla()) {
            notificacao.alertarOperador("Pedido #" + p.getId() + " em preparo acima do SLA de "
                    + slaPreparoMinutos + " minutos.");
        }
    }

    // ---------------- Relatórios (agregações) ----------------

    @Transactional(readOnly = true)
    public List<RelatorioDTO.PorStatus> resumoPorStatus() {
        return repository.resumoPorStatus();
    }

    @Transactional(readOnly = true)
    public List<RelatorioDTO.ProdutoVendido> maisVendidos() {
        return repository.maisVendidos(StatusPedido.CANCELADO);
    }
}
