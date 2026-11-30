package com.br.dtos;

import com.br.models.enums.FormaPagamento;
import com.br.models.enums.StatusPagamento;
import com.br.models.pagamento.Pagamento;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public final class PagamentoDTO {
    private PagamentoDTO() {
    }

    public record Request(@NotNull(message = "formaPagamento é obrigatória (PIX ou CARTAO)") FormaPagamento formaPagamento) {
    }

    /** Payload do webhook do gateway. */
    public record Webhook(@NotBlank(message = "idTransacaoGateway é obrigatório") String idTransacaoGateway,
                          @NotNull(message = "status é obrigatório (APROVADO ou RECUSADO)") StatusPagamento status) {
    }

    public record Response(Integer id, Integer idPedido, FormaPagamento formaPagamento,
                           StatusPagamento statusPagamento, BigDecimal valor, String idTransacaoGateway) {
        public static Response de(Pagamento p) {
            return new Response(p.getId(), p.getPedido().getId(), p.getFormaPagamento(),
                    p.getStatusPagamento(), p.getValor(), p.getIdTransacaoGateway());
        }
    }
}
