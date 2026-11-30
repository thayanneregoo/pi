package com.br.models.pagamento;

import com.br.models.enums.FormaPagamento;
import com.br.models.enums.StatusPagamento;
import com.br.models.pedido.Pedido;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Nenhum dado de cartão é guardado: apenas a referência da transação no gateway. */
@Entity
@Table(name = "TB_PAGAMENTO")
public class Pagamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pagamento")
    private Integer id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_pedido", nullable = false)
    private Pedido pedido;
    @Enumerated(EnumType.STRING)
    @Column(name = "forma_pagamento", nullable = false, length = 20)
    private FormaPagamento formaPagamento;
    @Enumerated(EnumType.STRING)
    @Column(name = "status_pagamento", nullable = false, length = 20)
    private StatusPagamento statusPagamento = StatusPagamento.AGUARDANDO;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;
    @Column(name = "id_transacao_gateway", nullable = false, unique = true, length = 100)
    private String idTransacaoGateway;
    @Column(name = "data_criacao", nullable = false)
    private LocalDateTime dataCriacao = LocalDateTime.now();

    public Pagamento() {
    }

    public Pagamento(Pedido pedido, FormaPagamento forma, BigDecimal valor, String idTransacaoGateway) {
        this.pedido = pedido;
        this.formaPagamento = forma;
        this.valor = valor;
        this.idTransacaoGateway = idTransacaoGateway;
    }

    public Integer getId() { return id; }
    public Pedido getPedido() { return pedido; }
    public FormaPagamento getFormaPagamento() { return formaPagamento; }
    public StatusPagamento getStatusPagamento() { return statusPagamento; }
    public void setStatusPagamento(StatusPagamento s) { this.statusPagamento = s; }
    public BigDecimal getValor() { return valor; }
    public String getIdTransacaoGateway() { return idTransacaoGateway; }
    public LocalDateTime getDataCriacao() { return dataCriacao; }
}
