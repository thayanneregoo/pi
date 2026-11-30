package com.br.dtos;

import com.br.models.enums.StatusPedido;

import java.math.BigDecimal;

public final class RelatorioDTO {
    private RelatorioDTO() {
    }

    public record PorStatus(StatusPedido status, Long quantidade, BigDecimal total) {
    }

    public record ProdutoVendido(String produto, Long quantidadeVendida) {
    }
}
