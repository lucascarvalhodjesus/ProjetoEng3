package io.github.lucascarvalho_oliveira.ControleGS.dto.etapa;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record EtapaRequestDto(
        @NotBlank(message = "Preencha os campos obrigatórios")
        String numeroLote,
        @NotBlank(message = "Preencha os campos obrigatórios")
        String descricao,
        @NotBlank(message = "Preencha os campos obrigatórios")
        String estacao,
        @NotBlank(message = "Preencha os campos obrigatórios")
        String peneira,
        @NotBlank(message = "Preencha os campos obrigatórios")
        String resultado,
        @NotBlank(message = "Preencha os campos obrigatórios")
        String idTulha,
        @NotNull(message = "Preencha os campos obrigatórios")
        String rota,
        @Positive(message = "Usuário não encontrado")
        int idUsuario
) {
}
