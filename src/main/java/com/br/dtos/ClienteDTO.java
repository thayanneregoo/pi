package com.br.dtos;

import com.br.models.pessoa.Cliente;
import jakarta.validation.constraints.*;

public final class ClienteDTO {
    private ClienteDTO() {
    }

    public record Request(
            @NotBlank(message = "nome é obrigatório") @Size(max = 100) String nome,
            @NotBlank(message = "telefone é obrigatório")
            @Pattern(regexp = "\\d{10,11}", message = "telefone deve conter apenas números, com DDD (10 ou 11 dígitos)")
            String telefone,
            @Email(message = "email inválido") @Size(max = 150) String email) {
    }

    public record Response(Integer id, String nome, String telefone, String email, boolean telefoneVerificado) {
        public static Response de(Cliente c) {
            return new Response(c.getId(), c.getNome(), c.getTelefone(), c.getEmail(), c.isTelefoneVerificado());
        }
    }

    public record OtpRequest(@NotBlank(message = "codigo é obrigatório") String codigo) {
    }

    /** Resposta da solicitação de OTP. Em produção o código seguiria por SMS/WhatsApp. */
    public record OtpResponse(String mensagem, String codigoSimulado) {
    }
}
