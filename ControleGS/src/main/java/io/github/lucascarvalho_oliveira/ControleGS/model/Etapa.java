package io.github.lucascarvalho_oliveira.ControleGS.model;

import io.github.lucascarvalho_oliveira.ControleGS.model.enums.Estacao;
import io.github.lucascarvalho_oliveira.ControleGS.model.enums.Resultado;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class Etapa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String descricao;

    @Enumerated(EnumType.STRING)
    private Estacao estacao;

    private String peneira;

    @Enumerated(EnumType.STRING)
    private Resultado resultado;

    private String rota;

    private LocalDateTime dataHora;

    @ManyToOne
    @JoinColumn(name = "lote_id")
    private Lote lote;

    @ManyToOne
    @JoinColumn(name = "tulha_id")
    private Tulha tulha;

    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    public boolean validar() {
        return descricao != null && !descricao.isBlank()
                && peneira != null && !peneira.isBlank()
                && estacao != null
                && resultado != null
                && tulha != null
                && usuario != null;
    }
}
