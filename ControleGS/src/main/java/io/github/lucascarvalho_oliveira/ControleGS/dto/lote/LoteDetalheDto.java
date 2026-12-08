package io.github.lucascarvalho_oliveira.ControleGS.dto.lote;

import io.github.lucascarvalho_oliveira.ControleGS.model.enums.SituacaoLote;

import java.util.List;

public record LoteDetalheDto(
        String numero,
        String dataEntrada,
        SituacaoLote situacao,
        String numeroOs,
        String cliente,
        List<MetaDto> metas,
        String retrabalhos
) {
}
