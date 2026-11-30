package com.br.models.pedido;

import com.br.models.enums.StatusPedido;
import com.br.models.pessoa.Funcionario;
import jakarta.persistence.*;

import java.time.LocalDateTime;

/** Cada alteração de status com data/hora e responsável (Estória 9). */
@Entity
@Table(name = "TB_HISTORICO_STATUS_PEDIDO")
public class HistoricoStatusPedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_pedido", nullable = false)
    private Pedido pedido;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusPedido status;
    @Column(name = "data_alteracao", nullable = false)
    private LocalDateTime dataAlteracao = LocalDateTime.now();
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_funcionario")
    private Funcionario usuarioResponsavel;
    @Column(length = 200)
    private String motivo;

    public HistoricoStatusPedido() {
    }

    public HistoricoStatusPedido(Pedido pedido, StatusPedido status, Funcionario responsavel, String motivo) {
        this.pedido = pedido;
        this.status = status;
        this.usuarioResponsavel = responsavel;
        this.motivo = motivo;
    }

    public Integer getId() { return id; }
    public Pedido getPedido() { return pedido; }
    public StatusPedido getStatus() { return status; }
    public LocalDateTime getDataAlteracao() { return dataAlteracao; }
    public Funcionario getUsuarioResponsavel() { return usuarioResponsavel; }
    public String getMotivo() { return motivo; }
}
