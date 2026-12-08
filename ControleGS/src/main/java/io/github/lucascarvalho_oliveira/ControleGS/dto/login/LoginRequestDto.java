package io.github.lucascarvalho_oliveira.ControleGS.dto.login;

import jakarta.validation.constraints.NotBlank;

public record LoginRequestDto(
        @NotBlank(message = "Informe o login")
        String login,
        @NotBlank(message = "Informe a senha")
        String senha
) {
}
