package com.br.services;

import com.br.dtos.PagamentoDTO;
import com.br.exceptions.ConflitoException;
import com.br.exceptions.RecursoNaoEncontradoException;
import com.br.exceptions.RegraNegocioException;
import com.br.models.enums.FormaPagamento;
import com.br.models.enums.StatusPagamento;
import com.br.models.enums.StatusPedido;
import com.br.models.enums.TipoEntrega;
import com.br.models.pagamento.Pagamento;
import com.br.models.pedido.Pedido;
import com.br.repositories.AreaEntregaRepository;
import com.br.repositories.PagamentoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class PagamentoService {
    private static final Logger log = LoggerFactory.getLogger(PagamentoService.class);

    private final PagamentoRepository repository;
    private final AreaEntregaRepository areaRepository;
    private final PedidoService pedidoService;
    private final NotificacaoService notificacao;
    private final int pixExpiracaoMinutos;

    public PagamentoService(PagamentoRepository repository, AreaEntregaRepository areaRepository,
                            PedidoService pedidoService, NotificacaoService notificacao,
                            @Value("${delivery.pix-expiracao-minutos:15}") int pixExpiracaoMinutos) {
        this.repository = repository;
        this.areaRepository = areaRepository;
        this.pedidoService = pedidoService;
        this.notificacao = notificacao;
        this.pixExpiracaoMinutos = pixExpiracaoMinutos;
    }

    /**
     * Inicia o pagamento (Estória 8). O id da transação é gerado aqui para simular o gateway;
     * dados de cartão nunca passam pelo banco próprio.
     */
    @Transactional
    public Pagamento iniciar(Integer pedidoId, PagamentoDTO.Request dto) {
        Pedido p = pedidoService.buscar(pedidoId);
        if (p.getStatus() != StatusPedido.PENDENTE) {
            throw new RegraNegocioException("Somente pedidos Pendentes podem receber pagamento.");
        }
        if (p.getItens().isEmpty()) {
            throw new RegraNegocioException("O pedido não possui itens.");
        }
        if (p.getTipoEntrega() == TipoEntrega.ENTREGA) {
            areaRepository.findByBairroIgnoreCase(p.getEndereco().getBairro()).ifPresent(a -> {
                if (p.getSubtotalProdutos().compareTo(a.getPedidoMinimo()) < 0) {
                    throw new RegraNegocioException("Pedido mínimo para o bairro " + a.getBairro()
                            + ": R$ " + a.getPedidoMinimo() + ".");
                }
            });
        }
        boolean emAndamento = repository.findByPedidoId(pedidoId).stream().anyMatch(pg ->
                pg.getStatusPagamento() == StatusPagamento.AGUARDANDO
                        || pg.getStatusPagamento() == StatusPagamento.APROVADO);
        if (emAndamento) {
            throw new ConflitoException("Já existe um pagamento em andamento ou aprovado para este pedido.");
        }
        return repository.save(new Pagamento(p, dto.formaPagamento(), p.getValorTotal(),
                dto.formaPagamento().name().toLowerCase() + "-" + UUID.randomUUID()));
    }

    /**
     * Webhook do gateway, idempotente: repetir a mesma notificação não altera nada.
     * Recusado permite nova tentativa (novo pagamento) enquanto o pedido estiver Pendente.
     */
    @Transactional
    public Pagamento processarWebhook(PagamentoDTO.Webhook dto) {
        Pagamento pg = repository.findByIdTransacaoGateway(dto.idTransacaoGateway())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Transação " + dto.idTransacaoGateway() + " não encontrada."));
        if (dto.status() != StatusPagamento.APROVADO && dto.status() != StatusPagamento.RECUSADO) {
            throw new RegraNegocioException("Webhook aceita apenas os status APROVADO ou RECUSADO.");
        }
        if (pg.getStatusPagamento() != StatusPagamento.AGUARDANDO) {
            return pg; // já processado: ignora duplicidade
        }
        Pedido pedido = pg.getPedido();
        if (dto.status() == StatusPagamento.APROVADO) {
            if (pedido.getStatus() != StatusPedido.PENDENTE) {
                pg.setStatusPagamento(StatusPagamento.ESTORNADO); // pedido já cancelado/expirado
                return repository.save(pg);
            }
            pg.setStatusPagamento(StatusPagamento.APROVADO);
            repository.save(pg);
            pedidoService.mudarStatus(pedido, StatusPedido.PAGAMENTO_APROVADO, null, "Pagamento aprovado");
        } else {
            pg.setStatusPagamento(StatusPagamento.RECUSADO);
            repository.save(pg);
            notificacao.notificarCliente(pedido.getCliente().getTelefone(),
                    "Pagamento do pedido #" + pedido.getId() + " recusado. Tente novamente.");
        }
        return pg;
    }

    @Transactional(readOnly = true)
    public List<Pagamento> listarPorPedido(Integer pedidoId) {
        pedidoService.buscar(pedidoId);
        return repository.findByPedidoId(pedidoId);
    }

    /** Pix pendente há mais de 15 minutos cancela o pedido automaticamente. */
    @Scheduled(fixedDelay = 60_000)
    @Transactional
    public void expirarPixPendentes() {
        LocalDateTime limite = LocalDateTime.now().minusMinutes(pixExpiracaoMinutos);
        for (Pagamento pg : repository.findByFormaPagamentoAndStatusPagamentoAndDataCriacaoBefore(
                FormaPagamento.PIX, StatusPagamento.AGUARDANDO, limite)) {
            pg.setStatusPagamento(StatusPagamento.RECUSADO);
            repository.save(pg);
            Pedido p = pg.getPedido();
            if (p.getStatus() == StatusPedido.PENDENTE) {
                pedidoService.cancelarPorSistema(p, "Pix não pago em " + pixExpiracaoMinutos + " minutos");
                log.info("Pedido {} cancelado por expiração do Pix.", p.getId());
            }
        }
    }
}
