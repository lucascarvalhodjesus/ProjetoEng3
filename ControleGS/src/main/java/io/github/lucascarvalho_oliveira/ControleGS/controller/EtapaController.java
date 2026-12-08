package io.github.lucascarvalho_oliveira.ControleGS.controller;

import io.github.lucascarvalho_oliveira.ControleGS.dto.etapa.EtapaRequestDto;
import io.github.lucascarvalho_oliveira.ControleGS.dto.etapa.RespostaDto;
import io.github.lucascarvalho_oliveira.ControleGS.dto.etapa.TulhaDto;
import io.github.lucascarvalho_oliveira.ControleGS.service.RegistroService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("etapa")
public class EtapaController {

    private final RegistroService serviceRegistro;

    public EtapaController(RegistroService serviceRegistro) {
        this.serviceRegistro = serviceRegistro;
    }

    @PostMapping("registrar")
    public ResponseEntity<RespostaDto> registrar(@Valid @RequestBody EtapaRequestDto dto) {
        return ResponseEntity.ok(serviceRegistro.registrarEtapa(dto));
    }

    @GetMapping("tulhas")
    public ResponseEntity<List<TulhaDto>> tulhas() {
        return ResponseEntity.ok(serviceRegistro.listarTulhas());
    }
}
