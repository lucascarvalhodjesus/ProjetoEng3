package io.github.lucascarvalho_oliveira.ControleGS.repository;

import io.github.lucascarvalho_oliveira.ControleGS.model.Lote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface LoteRepository extends JpaRepository<Lote, Integer> {

    @Query("select l from Lote l where l.numero = :numero")
    Lote buscarPorNumero(@Param("numero") String numero);

    @Query("select l from Lote l where l.ordemServico.numero = :numeroOs")
    Lote buscarPorOs(@Param("numeroOs") String numeroOs);

    @Query("select l from Lote l where l.dataEntrada = :data order by l.numero")
    List<Lote> buscarPorData(@Param("data") LocalDate data);

    @Query("select l from Lote l where l.situacao not in ('APROVADO', 'ARQUIVADO') order by l.dataEntrada")
    List<Lote> listarEmAndamento();
}
