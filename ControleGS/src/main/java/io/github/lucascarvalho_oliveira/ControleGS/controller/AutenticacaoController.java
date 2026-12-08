package io.github.lucascarvalho_oliveira.ControleGS.controller;

import io.github.lucascarvalho_oliveira.ControleGS.dto.login.LoginRequestDto;
import io.github.lucascarvalho_oliveira.ControleGS.dto.login.LoginRespostaDto;
import io.github.lucascarvalho_oliveira.ControleGS.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("autenticacao")
public class AutenticacaoController {

    private final UsuarioService serviceUsuario;

    public AutenticacaoController(UsuarioService serviceUsuario) {
        this.serviceUsuario = serviceUsuario;
    }

    @PostMapping("login")
    public ResponseEntity<LoginRespostaDto> login(@Valid @RequestBody LoginRequestDto dto) {
        return ResponseEntity.ok(serviceUsuario.login(dto));
    }
}
