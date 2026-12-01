package com.subtours.controller;

import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.subtours.dto.ExpedicaoRequestDTO;
import com.subtours.dto.ExpedicaoResponseDTO;
import com.subtours.enums.situacaoExpedicaoEnum;
import com.subtours.service.ExpedicaoService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/expedicoes")
@RequiredArgsConstructor
public class ExpedicaoController {

    private final ExpedicaoService service;

    @GetMapping
    public ResponseEntity<Page<ExpedicaoResponseDTO>> listarTodos(
            @PageableDefault(size = 10, sort = "inicio") Pageable pageable) {
        return ResponseEntity.ok(service.listarTodas(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExpedicaoResponseDTO> buscarExpedicao(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @GetMapping("/filtros")
    public ResponseEntity<List<ExpedicaoResponseDTO>> buscarComFiltros(
            @RequestParam(required = false) situacaoExpedicaoEnum situacao,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dataFim,
            @RequestParam(required = false) Long idCaverna,
            @RequestParam(required = false) BigDecimal orcamentoMinimo) {

        return ResponseEntity.ok(service.buscarComFiltros(situacao, dataInicio, dataFim, idCaverna, orcamentoMinimo));
    }

    @PostMapping
    public ResponseEntity<ExpedicaoResponseDTO> criarExpedicao(@Valid @RequestBody ExpedicaoRequestDTO dados) {
        ExpedicaoResponseDTO expedicaoSalva = service.criar(dados);

        URI loc = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(expedicaoSalva.getIdExped())
                .toUri();

        return ResponseEntity.created(loc).body(expedicaoSalva);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ExpedicaoResponseDTO> atualizarExpedicao(
            @Valid @RequestBody ExpedicaoRequestDTO dados,
            @PathVariable Long id) {
        return ResponseEntity.ok(service.atualizar(id, dados));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarExpedicao(@PathVariable Long id) {
        service.remover(id);
        return ResponseEntity.noContent().build();
    }
}