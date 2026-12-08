package io.github.lucascarvalho_oliveira.ControleGS.repository;

import io.github.lucascarvalho_oliveira.ControleGS.model.OrdemServico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrdemServicoRepository extends JpaRepository<OrdemServico, Integer> {

    @Query("select o from OrdemServico o where o.numero = :numero")
    OrdemServico buscarPorNumero(@Param("numero") String numero);
}
