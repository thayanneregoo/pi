package com.br.dtos;

import com.br.models.pedido.Avaliacao;
import jakarta.validation.constraints.*;

public final class AvaliacaoDTO {
    private AvaliacaoDTO() {
    }

    public record Request(@Min(value = 1, message = "nota mínima é 1") @Max(value = 5, message = "nota máxima é 5") int nota,
                          String comentario) {
    }

    public record RespostaRequest(@NotBlank(message = "resposta é obrigatória") String resposta) {
    }

    public record Response(Integer id, Integer idPedido, int nota, String comentario, String respostaRestaurante) {
        public static Response de(Avaliacao a) {
            return new Response(a.getId(), a.getPedido().getId(), a.getNota(), a.getComentario(),
                    a.getRespostaRestaurante());
        }
    }
}
