package com.br.dtos;

import com.br.models.pedido.Cupom;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public final class CupomDTO {
    private CupomDTO() {
    }

    public record Request(
            @NotBlank(message = "codigo é obrigatório") @Size(max = 30) String codigo,
            @NotNull @DecimalMin(value = "0.01", message = "percentual mínimo é 0,01")
            @DecimalMax(value = "100", message = "percentual máximo é 100") BigDecimal percentual) {
    }

    public record Response(Integer id, String codigo, BigDecimal percentual, boolean ativo) {
        public static Response de(Cupom c) {
            return new Response(c.getId(), c.getCodigo(), c.getPercentual(), c.isAtivo());
        }
    }
}
