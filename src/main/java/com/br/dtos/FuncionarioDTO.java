package com.br.dtos;

import com.br.models.enums.Papel;
import com.br.models.pessoa.Funcionario;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public final class FuncionarioDTO {
    private FuncionarioDTO() {
    }

    public record Request(@NotBlank(message = "nome é obrigatório") String nome,
                          @NotNull(message = "papel é obrigatório (OPERADOR ou GESTOR)") Papel papel) {
    }

    public record Response(Integer id, String nome, Papel papel) {
        public static Response de(Funcionario f) {
            return new Response(f.getId(), f.getNome(), f.getPapel());
        }
    }
}
