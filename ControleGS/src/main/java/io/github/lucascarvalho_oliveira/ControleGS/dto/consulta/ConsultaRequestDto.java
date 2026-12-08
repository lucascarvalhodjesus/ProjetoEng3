package io.github.lucascarvalho_oliveira.ControleGS.dto.consulta;

import jakarta.validation.constraints.NotBlank;

public record ConsultaRequestDto(
        @NotBlank(message = "Informe o filtro")
        String filtro
) {
}
