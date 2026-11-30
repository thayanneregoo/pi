package com.br.models.produto;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "TB_OPCAO")
public class Opcao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_opcao")
    private Integer id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_grupo_opcao", nullable = false)
    private GrupoOpcao grupo;
    @Column(nullable = false, length = 50)
    private String nome;
    @Column(name = "preco_adicional", nullable = false, precision = 10, scale = 2)
    private BigDecimal precoAdicional = BigDecimal.ZERO;

    public Opcao() {
    }

    public Opcao(String nome, BigDecimal precoAdicional) {
        this.nome = nome;
        this.precoAdicional = precoAdicional;
    }

    public Integer getId() { return id; }
    public GrupoOpcao getGrupo() { return grupo; }
    public void setGrupo(GrupoOpcao grupo) { this.grupo = grupo; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public BigDecimal getPrecoAdicional() { return precoAdicional; }
    public void setPrecoAdicional(BigDecimal p) { this.precoAdicional = p; }
}
