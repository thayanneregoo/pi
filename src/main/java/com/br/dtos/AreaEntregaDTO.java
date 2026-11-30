package com.br.dtos;

import com.br.models.pessoa.AreaEntrega;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public final class AreaEntregaDTO {
    private AreaEntregaDTO() {
    }

    public record Request(
            @NotBlank(message = "bairro é obrigatório") String bairro,
            @NotNull @PositiveOrZero(message = "taxaEntrega não pode ser negativa") BigDecimal taxaEntrega,
            @NotNull @PositiveOrZero(message = "pedidoMinimo não pode ser negativo") BigDecimal pedidoMinimo) {
    }

    public record Response(Integer id, String bairro, BigDecimal taxaEntrega, BigDecimal pedidoMinimo) {
        public static Response de(AreaEntrega a) {
            return new Response(a.getId(), a.getBairro(), a.getTaxaEntrega(), a.getPedidoMinimo());
        }
    }
}
