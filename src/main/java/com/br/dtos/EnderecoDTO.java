package com.br.dtos;

import com.br.models.pessoa.Endereco;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public final class EnderecoDTO {
    private EnderecoDTO() {
    }

    /** latitude/longitude vêm da geocodificação feita pelo front-end via API de mapas. */
    public record Request(
            @NotBlank(message = "rua é obrigatória") @Size(max = 150) String rua,
            @NotBlank(message = "numero é obrigatório") @Size(max = 10) String numero,
            @Size(max = 100) String complemento,
            @NotBlank(message = "bairro é obrigatório") @Size(max = 100) String bairro,
            @NotBlank(message = "cep é obrigatório")
            @Pattern(regexp = "\\d{5}-?\\d{3}", message = "cep deve estar no formato 00000-000") String cep,
            @Size(max = 150) String referencia,
            @NotNull(message = "latitude é obrigatória (geocodificação)")
            @DecimalMin("-90") @DecimalMax("90") BigDecimal latitude,
            @NotNull(message = "longitude é obrigatória (geocodificação)")
            @DecimalMin("-180") @DecimalMax("180") BigDecimal longitude) {
    }

    public record Response(Integer id, Integer idCliente, String rua, String numero, String complemento,
                           String bairro, String cep, String referencia, BigDecimal latitude,
                           BigDecimal longitude, boolean disponivelEntrega) {
        public static Response de(Endereco e) {
            return new Response(e.getId(), e.getCliente().getId(), e.getRua(), e.getNumero(),
                    e.getComplemento(), e.getBairro(), e.getCep(), e.getReferencia(),
                    e.getLatitude(), e.getLongitude(), e.isDisponivelEntrega());
        }
    }
}
