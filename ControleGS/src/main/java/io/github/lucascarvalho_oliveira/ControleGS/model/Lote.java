package io.github.lucascarvalho_oliveira.ControleGS.model;

import io.github.lucascarvalho_oliveira.ControleGS.exception.exceptions.RegraNegocioException;
import io.github.lucascarvalho_oliveira.ControleGS.model.enums.Estacao;
import io.github.lucascarvalho_oliveira.ControleGS.model.enums.Resultado;
import io.github.lucascarvalho_oliveira.ControleGS.model.enums.SituacaoLote;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
public class Lote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String numero;

    private LocalDate dataEntrada;

    @Enumerated(EnumType.STRING)
    private SituacaoLote situacao;

    @OneToOne
    @JoinColumn(name = "ordem_servico_id")
    private OrdemServico ordemServico;

    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @OneToMany(mappedBy = "lote")
    @OrderBy("dataHora, id")
    private List<Etapa> etapas = new ArrayList<>();

    public void registrarEtapa(Etapa e) {
        Estacao esperada = switch (situacao) {
            case RECEBIDO, EM_PENEIRAMENTO -> Estacao.PENEIRAO;
            case EM_CLASSIFICACAO_MESA -> Estacao.MESA;
            case EM_CLASSIFICACAO_ELETRONICA -> Estacao.ELETRONICA;
            default -> null;
        };
        if (esperada == null) {
            throw new RegraNegocioException("Lote já encerrado");
        }
        if (e.getEstacao() != esperada) {
            throw new RegraNegocioException("Lote não está nessa estação");
        }
        e.setLote(this);
        etapas.add(e);
    }

    public void atualizarSituacao(Resultado r) {
        SituacaoLote nova = null;
        if (situacao == SituacaoLote.RECEBIDO && r == Resultado.OK) {
            nova = SituacaoLote.EM_PENEIRAMENTO;
        } else if (situacao == SituacaoLote.EM_PENEIRAMENTO && r == Resultado.OK) {
            nova = SituacaoLote.EM_CLASSIFICACAO_MESA;
        } else if (situacao == SituacaoLote.EM_CLASSIFICACAO_MESA && r == Resultado.OK) {
            nova = SituacaoLote.EM_CLASSIFICACAO_ELETRONICA;
        } else if (situacao == SituacaoLote.EM_CLASSIFICACAO_MESA && r == Resultado.REV) {
            nova = SituacaoLote.EM_CLASSIFICACAO_MESA;
        } else if (situacao == SituacaoLote.EM_CLASSIFICACAO_ELETRONICA && r == Resultado.OK) {
            nova = SituacaoLote.APROVADO;
        } else if (situacao == SituacaoLote.EM_CLASSIFICACAO_ELETRONICA && r == Resultado.REV) {
            nova = SituacaoLote.EM_CLASSIFICACAO_MESA;
        } else if (situacao == SituacaoLote.EM_CLASSIFICACAO_ELETRONICA && r == Resultado.REC) {
            nova = SituacaoLote.EM_CLASSIFICACAO_ELETRONICA;
        }
        if (nova == null) {
            throw new RegraNegocioException("Resultado não permitido nessa estação");
        }
        situacao = nova;
    }

    public List<Etapa> getTimeline() {
        return etapas;
    }

    public int contarRetrabalhos() {
        int retrabalhos = 0;
        for (Etapa etapa : etapas) {
            if (etapa.getResultado() != Resultado.OK) {
                retrabalhos++;
            }
        }
        return retrabalhos;
    }
}
