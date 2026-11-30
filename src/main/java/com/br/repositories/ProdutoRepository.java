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
public interface ProdutoRepository extends JpaRepository<Produto, Integer> {
    List<Produto> findByStatus(StatusProduto status);
    List<Produto> findByCategoriaIgnoreCase(String categoria);
    List<Produto> findByCategoriaIgnoreCaseAndStatus(String categoria, StatusProduto status);
}
