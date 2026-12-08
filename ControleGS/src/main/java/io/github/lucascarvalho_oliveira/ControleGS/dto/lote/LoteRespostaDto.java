package io.github.lucascarvalho_oliveira.ControleGS.dto.lote;

import io.github.lucascarvalho_oliveira.ControleGS.model.enums.SituacaoLote;

public record LoteRespostaDto(
        String numero,
        String dataEntrada,
        SituacaoLote situacao,
        String numeroOs,
        String cliente
) {
}
