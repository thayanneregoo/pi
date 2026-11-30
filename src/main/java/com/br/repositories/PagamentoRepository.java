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
public interface PagamentoRepository extends JpaRepository<Pagamento, Integer> {
    List<Pagamento> findByPedidoId(Integer pedidoId);
    Optional<Pagamento> findByIdTransacaoGateway(String idTransacaoGateway);
    List<Pagamento> findByFormaPagamentoAndStatusPagamentoAndDataCriacaoBefore(
            FormaPagamento forma, StatusPagamento status, LocalDateTime limite);
}
