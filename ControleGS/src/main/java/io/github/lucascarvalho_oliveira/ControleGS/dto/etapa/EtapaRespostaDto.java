package io.github.lucascarvalho_oliveira.ControleGS.dto.etapa;

import io.github.lucascarvalho_oliveira.ControleGS.model.enums.Estacao;
import io.github.lucascarvalho_oliveira.ControleGS.model.enums.Resultado;

public record EtapaRespostaDto(
        String dataHora,
        String descricao,
        Estacao estacao,
        String peneira,
        String tulha,
        Resultado resultado,
        String rota,
        String usuario
) {
}
