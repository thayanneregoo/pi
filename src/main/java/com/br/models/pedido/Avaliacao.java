package com.br.models.pedido;

import jakarta.persistence.*;

@Entity
@Table(name = "TB_AVALIACAO")
public class Avaliacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_avaliacao")
    private Integer id;
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_pedido", nullable = false, unique = true)
    private Pedido pedido;
    @Column(nullable = false)
    private int nota;
    @Column(columnDefinition = "VARCHAR(MAX)")
    private String comentario;
    @Column(name = "resposta_restaurante", columnDefinition = "VARCHAR(MAX)")
    private String respostaRestaurante;

    public Avaliacao() {
    }

    public Avaliacao(Pedido pedido, int nota, String comentario) {
        this.pedido = pedido;
        this.nota = nota;
        this.comentario = comentario;
    }

    public Integer getId() { return id; }
    public Pedido getPedido() { return pedido; }
    public int getNota() { return nota; }
    public String getComentario() { return comentario; }
    public String getRespostaRestaurante() { return respostaRestaurante; }
    public void setRespostaRestaurante(String r) { this.respostaRestaurante = r; }
}
