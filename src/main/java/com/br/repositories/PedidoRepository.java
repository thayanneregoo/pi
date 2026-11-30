package com.br.repositories;

import com.br.dtos.RelatorioDTO;
import com.br.models.enums.StatusPedido;
import com.br.models.pedido.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Integer> {

    List<Pedido> findByClienteIdOrderByDataPedidoDesc(Integer clienteId);
    List<Pedido> findByStatusOrderByDataPedidoAsc(StatusPedido status);
    boolean existsByClienteId(Integer clienteId);
    boolean existsByEnderecoId(Integer enderecoId);

    /** Agregação: quantidade de pedidos e faturamento por status. */
    @Query("select new com.br.dtos.RelatorioDTO$PorStatus(p.status, count(p), sum(p.valorTotal)) "
            + "from Pedido p group by p.status")
    List<RelatorioDTO.PorStatus> resumoPorStatus();

    /** Agregação: produtos mais vendidos (exclui cancelados). */
    @Query("select new com.br.dtos.RelatorioDTO$ProdutoVendido(ip.produto.nome, sum(ip.quantidade)) "
            + "from ItemPedido ip where ip.pedido.status <> :cancelado "
            + "group by ip.produto.nome order by sum(ip.quantidade) desc")
    List<RelatorioDTO.ProdutoVendido> maisVendidos(@Param("cancelado") StatusPedido cancelado);
}
