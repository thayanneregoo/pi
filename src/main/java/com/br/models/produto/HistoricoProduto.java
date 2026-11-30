package com.br.models.produto;

import com.br.models.pessoa.Funcionario;
import jakarta.persistence.*;

import java.time.LocalDateTime;

/** Registra usuário e data/hora de toda alteração de preço ou status do produto. */
@Entity
@Table(name = "TB_HISTORICO_PRODUTO")
public class HistoricoProduto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_produto", nullable = false)
    private Produto produto;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_funcionario", nullable = false)
    private Funcionario funcionario;
    @Column(nullable = false, length = 20)
    private String campo;
    @Column(name = "valor_anterior", length = 100)
    private String valorAnterior;
    @Column(name = "valor_novo", length = 100)
    private String valorNovo;
    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora = LocalDateTime.now();

    public HistoricoProduto() {
    }

    public HistoricoProduto(Produto produto, Funcionario funcionario, String campo,
                            String valorAnterior, String valorNovo) {
        this.produto = produto;
        this.funcionario = funcionario;
        this.campo = campo;
        this.valorAnterior = valorAnterior;
        this.valorNovo = valorNovo;
    }

    public Integer getId() { return id; }
    public String getCampo() { return campo; }
    public String getValorAnterior() { return valorAnterior; }
    public String getValorNovo() { return valorNovo; }
    public LocalDateTime getDataHora() { return dataHora; }
    public Funcionario getFuncionario() { return funcionario; }
}
