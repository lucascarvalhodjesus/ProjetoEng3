package io.github.lucascarvalho_oliveira.ControleGS.service;

import io.github.lucascarvalho_oliveira.ControleGS.dto.etapa.EtapaRespostaDto;
import io.github.lucascarvalho_oliveira.ControleGS.dto.lote.LoteRespostaDto;
import io.github.lucascarvalho_oliveira.ControleGS.exception.exceptions.LoteNaoEncontradoException;
import io.github.lucascarvalho_oliveira.ControleGS.exception.exceptions.RegraNegocioException;
import io.github.lucascarvalho_oliveira.ControleGS.model.Etapa;
import io.github.lucascarvalho_oliveira.ControleGS.model.Lote;
import io.github.lucascarvalho_oliveira.ControleGS.repository.EtapaRepository;
import io.github.lucascarvalho_oliveira.ControleGS.repository.LoteRepository;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class ConsultaService {

    private final LoteRepository repositoryLote;
    private final EtapaRepository repositoryEtapa;
    private final TextoAdapter adapter;

    public ConsultaService(LoteRepository repositoryLote, EtapaRepository repositoryEtapa, TextoAdapter adapter) {
        this.repositoryLote = repositoryLote;
        this.repositoryEtapa = repositoryEtapa;
        this.adapter = adapter;
    }

    public List<LoteRespostaDto> consultar(String filtro) {
        String texto = filtro.trim();
        try {
            return converter(repositoryLote.buscarPorData(adapter.paraData(texto)));
        } catch (RegraNegocioException e) {
        }

        Lote lote = repositoryLote.buscarPorNumero(texto);
        if (lote == null) {
            lote = repositoryLote.buscarPorOs(texto);
        }
        List<Lote> lotes = new ArrayList<>();
        if (lote != null) {
            lotes.add(lote);
        }
        return converter(lotes);
    }

    public List<EtapaRespostaDto> timeline(String numeroLote) {
        Lote lote = repositoryLote.buscarPorNumero(numeroLote.trim());
        if (lote == null) {
            throw new LoteNaoEncontradoException("Lote não encontrado");
        }

        List<EtapaRespostaDto> timeline = new ArrayList<>();
        for (Etapa etapa : repositoryEtapa.listarPorLote(lote.getId())) {
            String rota = "";
            if (etapa.getRota() != null) {
                rota = etapa.getRota();
            }
            timeline.add(new EtapaRespostaDto(
                    etapa.getDataHora().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")),
                    etapa.getDescricao(),
                    etapa.getEstacao(),
                    etapa.getPeneira(),
                    etapa.getTulha().getCodigo(),
                    etapa.getResultado(),
                    rota,
                    etapa.getUsuario().getNome()));
        }
        return timeline;
    }

    public List<LoteRespostaDto> lotesEmAndamento() {
        return converter(repositoryLote.listarEmAndamento());
    }

    private List<LoteRespostaDto> converter(List<Lote> lotes) {
        List<LoteRespostaDto> resposta = new ArrayList<>();
        for (Lote lote : lotes) {
            resposta.add(new LoteRespostaDto(
                    lote.getNumero(),
                    adapter.paraTexto(lote.getDataEntrada()),
                    lote.getSituacao(),
                    lote.getOrdemServico().getNumero(),
                    lote.getOrdemServico().getCliente()));
        }
        return resposta;
    }
}
