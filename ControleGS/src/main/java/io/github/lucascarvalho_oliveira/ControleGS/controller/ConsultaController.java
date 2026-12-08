package io.github.lucascarvalho_oliveira.ControleGS.controller;

import io.github.lucascarvalho_oliveira.ControleGS.dto.consulta.ConsultaRequestDto;
import io.github.lucascarvalho_oliveira.ControleGS.dto.etapa.EtapaRespostaDto;
import io.github.lucascarvalho_oliveira.ControleGS.dto.lote.LoteBuscaRequestDto;
import io.github.lucascarvalho_oliveira.ControleGS.dto.lote.LoteRespostaDto;
import io.github.lucascarvalho_oliveira.ControleGS.service.ConsultaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("consulta")
public class ConsultaController {

    private final ConsultaService serviceConsulta;

    public ConsultaController(ConsultaService serviceConsulta) {
        this.serviceConsulta = serviceConsulta;
    }

    @GetMapping("lotes")
    public ResponseEntity<List<LoteRespostaDto>> consultar(@Valid ConsultaRequestDto dto) {
        return ResponseEntity.ok(serviceConsulta.consultar(dto.filtro()));
    }

    @GetMapping("timeline")
    public ResponseEntity<List<EtapaRespostaDto>> timeline(@Valid LoteBuscaRequestDto dto) {
        return ResponseEntity.ok(serviceConsulta.timeline(dto.numeroLote()));
    }

    @GetMapping("andamento")
    public ResponseEntity<List<LoteRespostaDto>> lotesEmAndamento() {
        return ResponseEntity.ok(serviceConsulta.lotesEmAndamento());
    }
}
