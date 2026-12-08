package io.github.lucascarvalho_oliveira.ControleGS.controller;

import io.github.lucascarvalho_oliveira.ControleGS.dto.lote.LoteBuscaRequestDto;
import io.github.lucascarvalho_oliveira.ControleGS.dto.lote.LoteDetalheDto;
import io.github.lucascarvalho_oliveira.ControleGS.dto.lote.LoteRequestDto;
import io.github.lucascarvalho_oliveira.ControleGS.dto.lote.LoteRespostaDto;
import io.github.lucascarvalho_oliveira.ControleGS.service.RegistroService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("lote")
public class LoteController {

    private final RegistroService serviceRegistro;

    public LoteController(RegistroService serviceRegistro) {
        this.serviceRegistro = serviceRegistro;
    }

    @PostMapping("cadastrar")
    public ResponseEntity<LoteRespostaDto> cadastrar(@Valid @RequestBody LoteRequestDto dto) {
        return ResponseEntity.ok(serviceRegistro.cadastrarLote(dto));
    }

    @GetMapping("buscar")
    public ResponseEntity<LoteDetalheDto> buscar(@Valid LoteBuscaRequestDto dto) {
        return ResponseEntity.ok(serviceRegistro.buscarLote(dto.numeroLote()));
    }
}
