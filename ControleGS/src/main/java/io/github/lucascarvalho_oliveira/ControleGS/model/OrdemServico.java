package io.github.lucascarvalho_oliveira.ControleGS.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
public class OrdemServico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String numero;

    private String cliente;

    private LocalDate dataEmissao;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "ordem_servico_id", nullable = false)
    private List<MetaPeneira> metas = new ArrayList<>();

    public MetaPeneira getMeta(String peneira) {
        for (MetaPeneira meta : metas) {
            if (meta.getPeneira().equals(peneira)) {
                return meta;
            }
        }
        return null;
    }
}
