package io.github.lucascarvalho_oliveira.ControleGS.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class MetaPeneira {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String peneira;

    private int metaDefeitos;
}
