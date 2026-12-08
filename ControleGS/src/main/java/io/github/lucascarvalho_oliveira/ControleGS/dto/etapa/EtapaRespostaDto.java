package io.github.lucascarvalho_oliveira.ControleGS.dto.etapa;

import io.github.lucascarvalho_oliveira.ControleGS.model.enums.Estacao;
import io.github.lucascarvalho_oliveira.ControleGS.model.enums.Resultado;

public record EtapaRespostaDto(
        String dataHora,
        Estacao estacao,
        String peneira,
        String tulha,
        Resultado resultado,
        String usuario
) {
}
