package com.br.models.produto;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "TB_GRUPO_OPCAO")
public class GrupoOpcao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_grupo_opcao")
    private Integer id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_produto", nullable = false)
    private Produto produto;
    @Column(nullable = false, length = 50)
    private String nome;
    @Column(nullable = false)
    private boolean obrigatorio;
    @Column(name = "min_selecoes", nullable = false)
    private int minSelecoes;
    @Column(name = "max_selecoes", nullable = false)
    private int maxSelecoes;
    @OneToMany(mappedBy = "grupo", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Opcao> opcoes = new ArrayList<>();

    public GrupoOpcao() {
    }

    public Integer getId() { return id; }
    public Produto getProduto() { return produto; }
    public void setProduto(Produto produto) { this.produto = produto; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public boolean isObrigatorio() { return obrigatorio; }
    public void setObrigatorio(boolean obrigatorio) { this.obrigatorio = obrigatorio; }
    public int getMinSelecoes() { return minSelecoes; }
    public void setMinSelecoes(int minSelecoes) { this.minSelecoes = minSelecoes; }
    public int getMaxSelecoes() { return maxSelecoes; }
    public void setMaxSelecoes(int maxSelecoes) { this.maxSelecoes = maxSelecoes; }
    public List<Opcao> getOpcoes() { return opcoes; }

    public void adicionarOpcao(Opcao o) {
        o.setGrupo(this);
        opcoes.add(o);
    }
}
