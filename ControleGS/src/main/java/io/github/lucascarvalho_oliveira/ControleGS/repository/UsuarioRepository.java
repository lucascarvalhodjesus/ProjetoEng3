package io.github.lucascarvalho_oliveira.ControleGS.repository;

import io.github.lucascarvalho_oliveira.ControleGS.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    @Query("select u from Usuario u where u.login = :login")
    Usuario buscarPorLogin(@Param("login") String login);
}
