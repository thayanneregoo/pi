package com.br.repositories;

import com.br.models.enums.*;
import com.br.models.pagamento.*;
import com.br.models.pedido.*;
import com.br.models.pessoa.*;
import com.br.models.produto.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface HistoricoStatusPedidoRepository extends JpaRepository<HistoricoStatusPedido, Integer> {
    List<HistoricoStatusPedido> findByPedidoIdOrderByDataAlteracaoAsc(Integer pedidoId);

    /** Pedidos que estão em um status desde antes do limite (alerta de SLA de preparo). */
    @Query("select h.pedido from HistoricoStatusPedido h where h.status = :status "
            + "and h.dataAlteracao < :limite and h.pedido.status = :status")
    List<Pedido> pedidosParadosDesde(@Param("status") StatusPedido status, @Param("limite") LocalDateTime limite);
}
