package com.br.models.pedido;

import com.br.models.produto.Opcao;
import jakarta.persistence.*;

@Entity
@Table(name = "TB_ITEM_OPCAO")
public class ItemOpcao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_item_opcao")
    private Integer id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_item", nullable = false)
    private ItemPedido item;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_opcao", nullable = false)
    private Opcao opcao;

    public ItemOpcao() {
    }

    public ItemOpcao(Opcao opcao) {
        this.opcao = opcao;
    }

    public Integer getId() { return id; }
    public ItemPedido getItem() { return item; }
    public void setItem(ItemPedido item) { this.item = item; }
    public Opcao getOpcao() { return opcao; }
}
