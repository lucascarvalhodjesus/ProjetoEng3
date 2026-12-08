package io.github.lucascarvalho_oliveira.ControleGS.exception;

public record ErroResponse(
        int status,
        String mensagem
) {
}
