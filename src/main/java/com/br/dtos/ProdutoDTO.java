package com.br.dtos;

import com.br.models.enums.StatusProduto;
import com.br.models.produto.GrupoOpcao;
import com.br.models.produto.HistoricoProduto;
import com.br.models.produto.Opcao;
import com.br.models.produto.Produto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class ProdutoDTO {
    private ProdutoDTO() {
    }

    public record Request(
            @NotBlank(message = "nome não pode ser vazio") @Size(max = 100) String nome,
            String descricao,
            @NotNull(message = "preco é obrigatório") @Positive(message = "preco deve ser maior que zero") BigDecimal preco,
            @NotBlank(message = "categoria é obrigatória") @Size(max = 50) String categoria,
            @Size(max = 255) String fotoUrl) {
    }

    public record StatusRequest(@NotNull(message = "status é obrigatório (ATIVO ou PAUSADO)") StatusProduto status) {
    }

    public record Response(Integer id, String nome, String descricao, BigDecimal preco,
                          String categoria, String fotoUrl, StatusProduto status) {
        public static Response de(Produto p) {
            return new Response(p.getId(), p.getNome(), p.getDescricao(), p.getPreco(),
                    p.getCategoria(), p.getFotoUrl(), p.getStatus());
        }
    }

    public record OpcaoRequest(@NotBlank(message = "nome da opção é obrigatório") @Size(max = 50) String nome,
                               @PositiveOrZero(message = "precoAdicional não pode ser negativo") BigDecimal precoAdicional) {
    }

    public record GrupoRequest(
            @NotBlank(message = "nome do grupo é obrigatório") @Size(max = 50) String nome,
            boolean obrigatorio,
            @PositiveOrZero int minSelecoes,
            @Positive(message = "maxSelecoes deve ser pelo menos 1") int maxSelecoes,
            @NotEmpty(message = "informe ao menos uma opção") List<@Valid OpcaoRequest> opcoes) {
    }

    public record OpcaoResponse(Integer id, String nome, BigDecimal precoAdicional) {
        public static OpcaoResponse de(Opcao o) {
            return new OpcaoResponse(o.getId(), o.getNome(), o.getPrecoAdicional());
        }
    }

    public record GrupoResponse(Integer id, String nome, boolean obrigatorio, int minSelecoes,
                                int maxSelecoes, List<OpcaoResponse> opcoes) {
        public static GrupoResponse de(GrupoOpcao g) {
            return new GrupoResponse(g.getId(), g.getNome(), g.isObrigatorio(), g.getMinSelecoes(),
                    g.getMaxSelecoes(), g.getOpcoes().stream().map(OpcaoResponse::de).toList());
        }
    }

    public record HistoricoResponse(String campo, String valorAnterior, String valorNovo,
                                    String funcionario, LocalDateTime dataHora) {
        public static HistoricoResponse de(HistoricoProduto h) {
            return new HistoricoResponse(h.getCampo(), h.getValorAnterior(), h.getValorNovo(),
                    h.getFuncionario().getNome(), h.getDataHora());
        }
    }
}
