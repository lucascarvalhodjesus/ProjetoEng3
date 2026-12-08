package io.github.lucascarvalho_oliveira.ControleGS.dto.lote;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record LoteRequestDto(
        @NotBlank(message = "Preencha todos os campos")
        String numero,
        @NotBlank(message = "Preencha todos os campos")
        String numeroOs,
        @NotBlank(message = "Preencha todos os campos")
        String cliente,
        @NotBlank(message = "Preencha todos os campos")
        String dataEmissao,
        @NotNull(message = "Informe ao menos uma meta de peneira")
        List<MetaDto> metas,
        @Positive(message = "Usuário não encontrado")
        int idUsuario
) {
}
