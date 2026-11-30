package com.br.models.pessoa;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "TB_AREA_ENTREGA")
public class AreaEntrega {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_area")
    private Integer id;
    @Column(nullable = false, unique = true, length = 100)
    private String bairro;
    @Column(name = "taxa_entrega", nullable = false, precision = 10, scale = 2)
    private BigDecimal taxaEntrega;
    @Column(name = "pedido_minimo", nullable = false, precision = 10, scale = 2)
    private BigDecimal pedidoMinimo = BigDecimal.ZERO;

    public AreaEntrega() {
    }

    public AreaEntrega(String bairro, BigDecimal taxaEntrega, BigDecimal pedidoMinimo) {
        this.bairro = bairro;
        this.taxaEntrega = taxaEntrega;
        this.pedidoMinimo = pedidoMinimo;
    }

    public Integer getId() { return id; }
    public String getBairro() { return bairro; }
    public void setBairro(String bairro) { this.bairro = bairro; }
    public BigDecimal getTaxaEntrega() { return taxaEntrega; }
    public void setTaxaEntrega(BigDecimal t) { this.taxaEntrega = t; }
    public BigDecimal getPedidoMinimo() { return pedidoMinimo; }
    public void setPedidoMinimo(BigDecimal p) { this.pedidoMinimo = p; }
}
