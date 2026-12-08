package io.github.lucascarvalho_oliveira.ControleGS.service;

import io.github.lucascarvalho_oliveira.ControleGS.config.PasswordConfig;
import io.github.lucascarvalho_oliveira.ControleGS.dto.login.LoginRequestDto;
import io.github.lucascarvalho_oliveira.ControleGS.dto.login.LoginRespostaDto;
import io.github.lucascarvalho_oliveira.ControleGS.exception.exceptions.LoginException;
import io.github.lucascarvalho_oliveira.ControleGS.exception.exceptions.RegraNegocioException;
import io.github.lucascarvalho_oliveira.ControleGS.model.Usuario;
import io.github.lucascarvalho_oliveira.ControleGS.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService {

    private final UsuarioRepository repositoryUsuario;
    private final PasswordConfig configPassword;

    public UsuarioService(UsuarioRepository repositoryUsuario, PasswordConfig configPassword) {
        this.repositoryUsuario = repositoryUsuario;
        this.configPassword = configPassword;
    }

    public LoginRespostaDto login(LoginRequestDto dto) {
        Usuario usuario = repositoryUsuario.buscarPorLogin(dto.login());
        if (usuario == null || !usuario.isAtivo()
                || !configPassword.passwordEncoder().matches(dto.senha(), usuario.getSenhaHash())) {
            throw new LoginException("Login ou senha inválidos");
        }
        return new LoginRespostaDto(usuario.getId(), usuario.getNome());
    }

    public Usuario buscarUsuario(int id) {
        return repositoryUsuario.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Usuário não encontrado"));
    }
}
