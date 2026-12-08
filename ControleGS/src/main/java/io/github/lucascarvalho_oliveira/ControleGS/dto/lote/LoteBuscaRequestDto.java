package io.github.lucascarvalho_oliveira.ControleGS.dto.lote;

import jakarta.validation.constraints.NotBlank;

public record LoteBuscaRequestDto(
        @NotBlank(message = "Informe o número do lote")
        String numeroLote
) {
}
