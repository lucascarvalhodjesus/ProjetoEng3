package io.github.lucascarvalho_oliveira.ControleGS.service;

import io.github.lucascarvalho_oliveira.ControleGS.dto.etapa.EtapaRequestDto;
import io.github.lucascarvalho_oliveira.ControleGS.dto.lote.LoteDetalheDto;
import io.github.lucascarvalho_oliveira.ControleGS.dto.lote.LoteRequestDto;
import io.github.lucascarvalho_oliveira.ControleGS.dto.lote.LoteRespostaDto;
import io.github.lucascarvalho_oliveira.ControleGS.dto.lote.MetaDto;
import io.github.lucascarvalho_oliveira.ControleGS.dto.etapa.RespostaDto;
import io.github.lucascarvalho_oliveira.ControleGS.dto.etapa.TulhaDto;
import io.github.lucascarvalho_oliveira.ControleGS.exception.exceptions.LoteNaoEncontradoException;
import io.github.lucascarvalho_oliveira.ControleGS.exception.exceptions.RegraNegocioException;
import io.github.lucascarvalho_oliveira.ControleGS.model.Etapa;
import io.github.lucascarvalho_oliveira.ControleGS.model.Lote;
import io.github.lucascarvalho_oliveira.ControleGS.model.MetaPeneira;
import io.github.lucascarvalho_oliveira.ControleGS.model.OrdemServico;
import io.github.lucascarvalho_oliveira.ControleGS.model.Tulha;
import io.github.lucascarvalho_oliveira.ControleGS.model.enums.Estacao;
import io.github.lucascarvalho_oliveira.ControleGS.model.enums.Resultado;
import io.github.lucascarvalho_oliveira.ControleGS.model.enums.SituacaoLote;
import io.github.lucascarvalho_oliveira.ControleGS.repository.EtapaRepository;
import io.github.lucascarvalho_oliveira.ControleGS.repository.LoteRepository;
import io.github.lucascarvalho_oliveira.ControleGS.repository.OrdemServicoRepository;
import io.github.lucascarvalho_oliveira.ControleGS.repository.TulhaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class RegistroService {

    private final LoteRepository repositoryLote;
    private final OrdemServicoRepository repositoryOrdemServico;
    private final EtapaRepository repositoryEtapa;
    private final TulhaRepository repositoryTulha;
    private final UsuarioService serviceUsuario;
    private final TextoAdapter adapter;

    public RegistroService(LoteRepository repositoryLote, OrdemServicoRepository repositoryOrdemServico,
                           EtapaRepository repositoryEtapa, TulhaRepository repositoryTulha,
                           UsuarioService serviceUsuario, TextoAdapter adapter) {
        this.repositoryLote = repositoryLote;
        this.repositoryOrdemServico = repositoryOrdemServico;
        this.repositoryEtapa = repositoryEtapa;
        this.repositoryTulha = repositoryTulha;
        this.serviceUsuario = serviceUsuario;
        this.adapter = adapter;
    }

    @Transactional
    public LoteRespostaDto cadastrarLote(LoteRequestDto dto) {
        OrdemServico os = new OrdemServico();
        os.setNumero(dto.numeroOs().trim());
        os.setCliente(dto.cliente().trim());
        os.setDataEmissao(adapter.paraData(dto.dataEmissao()));
        for (MetaDto metaDto : dto.metas()) {
            if (!metaDto.peneira().isBlank()) {
                MetaPeneira meta = new MetaPeneira();
                meta.setPeneira(metaDto.peneira().trim());
                meta.setMetaDefeitos(adapter.paraValor(metaDto.metaDefeitos()));
                os.getMetas().add(meta);
            }
        }

        if (os.getMetas().isEmpty()) {
            throw new RegraNegocioException("Informe ao menos uma meta de peneira");
        }
        if (repositoryLote.buscarPorNumero(dto.numero().trim()) != null) {
            throw new RegraNegocioException("Lote já cadastrado");
        }
        if (repositoryOrdemServico.buscarPorNumero(os.getNumero()) != null) {
            throw new RegraNegocioException("OS já cadastrada");
        }
        repositoryOrdemServico.save(os);

        Lote lote = new Lote();
        lote.setNumero(dto.numero().trim());
        lote.setDataEntrada(LocalDate.now());
        lote.setSituacao(SituacaoLote.RECEBIDO);
        lote.setOrdemServico(os);
        lote.setUsuario(serviceUsuario.buscarUsuario(dto.idUsuario()));
        repositoryLote.save(lote);

        return new LoteRespostaDto(
                lote.getNumero(),
                adapter.paraTexto(lote.getDataEntrada()),
                lote.getSituacao(),
                os.getNumero(),
                os.getCliente());
    }

    @Transactional
    public RespostaDto registrarEtapa(EtapaRequestDto dto) {
        Etapa etapa = new Etapa();
        etapa.setDescricao(dto.descricao().trim());
        etapa.setPeneira(dto.peneira().trim());
        etapa.setEstacao(Estacao.valueOf(dto.estacao()));
        etapa.setResultado(Resultado.valueOf(dto.resultado()));
        etapa.setTulha(repositoryTulha.findById(adapter.paraValor(dto.idTulha())).orElse(null));
        etapa.setUsuario(serviceUsuario.buscarUsuario(dto.idUsuario()));
        etapa.setDataHora(LocalDateTime.now());
        if (!dto.rota().isBlank()) {
            etapa.setRota(dto.rota().trim());
        }

        if (!etapa.validar()) {
            throw new RegraNegocioException("Preencha os campos obrigatórios");
        }
        Lote lote = buscarPorNumero(dto.numeroLote());
        if (lote.getOrdemServico().getMeta(etapa.getPeneira()) == null) {
            throw new RegraNegocioException("Peneira sem meta na OS");
        }

        lote.registrarEtapa(etapa);
        repositoryEtapa.save(etapa);
        lote.atualizarSituacao(etapa.getResultado());
        if (lote.getSituacao() == SituacaoLote.APROVADO) {
            lote.setSituacao(SituacaoLote.ARQUIVADO);
        }
        repositoryLote.save(lote);

        return new RespostaDto("Etapa registrada");
    }

    @Transactional(readOnly = true)
    public LoteDetalheDto buscarLote(String numeroLote) {
        Lote lote = buscarPorNumero(numeroLote.trim());
        OrdemServico os = lote.getOrdemServico();

        List<MetaDto> metas = new ArrayList<>();
        for (MetaPeneira meta : os.getMetas()) {
            metas.add(new MetaDto(meta.getPeneira(), adapter.paraTexto(meta.getMetaDefeitos())));
        }

        return new LoteDetalheDto(
                lote.getNumero(),
                adapter.paraTexto(lote.getDataEntrada()),
                lote.getSituacao(),
                os.getNumero(),
                os.getCliente(),
                metas,
                adapter.paraTexto(lote.contarRetrabalhos()));
    }

    public List<TulhaDto> listarTulhas() {
        List<TulhaDto> tulhas = new ArrayList<>();
        for (Tulha tulha : repositoryTulha.findAll(Sort.by("codigo"))) {
            tulhas.add(new TulhaDto(tulha.getId(), tulha.getCodigo(), tulha.getDescricao()));
        }
        return tulhas;
    }

    private Lote buscarPorNumero(String numeroLote) {
        Lote lote = repositoryLote.buscarPorNumero(numeroLote);
        if (lote == null) {
            throw new LoteNaoEncontradoException("Lote não encontrado");
        }
        return lote;
    }
}
