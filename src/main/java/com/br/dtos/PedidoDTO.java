package com.br.dtos;

import com.br.models.enums.StatusPedido;
import com.br.models.enums.TipoEntrega;
import com.br.models.pedido.HistoricoStatusPedido;
import com.br.models.pedido.ItemPedido;
import com.br.models.pedido.Pedido;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class PedidoDTO {
    private PedidoDTO() {
    }

    public record CriarRequest(@NotNull(message = "clienteId é obrigatório") Integer clienteId,
                               @NotNull(message = "tipoEntrega é obrigatório (ENTREGA ou RETIRADA)") TipoEntrega tipoEntrega,
                               Integer enderecoId) {
    }

    public record EntregaRequest(@NotNull(message = "tipoEntrega é obrigatório") TipoEntrega tipoEntrega,
                                 Integer enderecoId) {
    }

    public record ItemRequest(@NotNull(message = "produtoId é obrigatório") Integer produtoId,
                              @Positive(message = "quantidade deve ser maior que zero") int quantidade,
                              @Size(max = 200) String observacao,
                              List<Integer> opcoesIds) {
    }

    public record CupomRequest(@NotBlank(message = "codigo é obrigatório") String codigo) {
    }

    public record CancelamentoClienteRequest(@NotNull(message = "clienteId é obrigatório") Integer clienteId) {
    }

    public record StatusRequest(@NotNull(message = "novoStatus é obrigatório") StatusPedido novoStatus,
                                @Size(max = 200) String motivo) {
    }

    public record ItemResponse(Integer id, Integer produtoId, String produto, int quantidade,
                               BigDecimal precoUnitario, BigDecimal subtotal, String observacao,
                               List<String> opcoes) {
        public static ItemResponse de(ItemPedido i) {
            return new ItemResponse(i.getId(), i.getProduto().getId(), i.getProduto().getNome(),
                    i.getQuantidade(), i.getPrecoUnitario(), i.getSubtotal(), i.getObservacao(),
                    i.getOpcoes().stream().map(o -> o.getOpcao().getNome()).toList());
        }
    }

    public record Response(Integer id, Integer clienteId, Integer enderecoId, TipoEntrega tipoEntrega,
                           LocalDateTime dataPedido, String status, BigDecimal subtotalProdutos,
                           BigDecimal taxaEntrega, BigDecimal descontoCupom, BigDecimal valorTotal,
                           List<ItemResponse> itens) {
        public static Response de(Pedido p) {
            return new Response(p.getId(), p.getCliente().getId(),
                    p.getEndereco() == null ? null : p.getEndereco().getId(), p.getTipoEntrega(),
                    p.getDataPedido(), p.getStatus().getDescricao(), p.getSubtotalProdutos(),
                    p.getTaxaEntrega(), p.getDescontoCupom(), p.getValorTotal(),
                    p.getItens().stream().map(ItemResponse::de).toList());
        }
    }

    public record HistoricoResponse(String status, LocalDateTime dataAlteracao, String responsavel, String motivo) {
        public static HistoricoResponse de(HistoricoStatusPedido h) {
            return new HistoricoResponse(h.getStatus().getDescricao(), h.getDataAlteracao(),
                    h.getUsuarioResponsavel() == null ? "sistema" : h.getUsuarioResponsavel().getNome(),
                    h.getMotivo());
        }
    }
}
