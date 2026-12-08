package io.github.lucascarvalho_oliveira.ControleGS.repository;

import io.github.lucascarvalho_oliveira.ControleGS.model.Etapa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EtapaRepository extends JpaRepository<Etapa, Integer> {

    @Query("select e from Etapa e where e.lote.id = :idLote order by e.dataHora, e.id")
    List<Etapa> listarPorLote(@Param("idLote") int idLote);
}
