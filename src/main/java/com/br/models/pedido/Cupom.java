package com.br.models.pedido;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "TB_CUPOM")
public class Cupom {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cupom")
    private Integer id;
    @Column(nullable = false, unique = true, length = 30)
    private String codigo;
    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal percentual;
    @Column(nullable = false)
    private boolean ativo = true;

    public Cupom() {
    }

    public Cupom(String codigo, BigDecimal percentual) {
        this.codigo = codigo;
        this.percentual = percentual;
    }

    public Integer getId() { return id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public BigDecimal getPercentual() { return percentual; }
    public void setPercentual(BigDecimal percentual) { this.percentual = percentual; }
    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }
}
