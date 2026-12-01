package com.subtours.controller;

import java.net.URI;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springdoc.core.annotations.ParameterObject;

import com.subtours.dto.Caverna.CavernaRequestDTO;
import com.subtours.dto.Caverna.CavernaResponseDTO;
import com.subtours.service.CavernaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/caverna")
@Tag(name = "Caverna", description = "Gerenciamento do cadastro de cavernas")
@SecurityRequirement(name = "bearerAuth")
public class CavernaController {

    private final CavernaService service;

    public CavernaController(CavernaService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
    @Operation(summary = "Cadastrar nova caverna", operationId = "criarCaverna")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Caverna cadastrada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "401", description = "Usuário não autenticado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "409", description = "Já existe uma caverna com o mesmo código ambiental")
    })
    public ResponseEntity<CavernaResponseDTO> criar(@RequestBody @Valid CavernaRequestDTO dto) {
        CavernaResponseDTO criada = service.criar(dto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(criada.idCaverna())
                .toUri();
        return ResponseEntity.created(location).body(criada);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('CONSULTA', 'PESQUISADOR', 'ADMINISTRADOR')")
    @Operation(summary = "Listar cavernas paginadas", operationId = "listarCavernas")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de cavernas retornada com sucesso"),
            @ApiResponse(responseCode = "401", description = "Usuário não autenticado")
    })
    public ResponseEntity<Page<CavernaResponseDTO>> listar(
            @ParameterObject @PageableDefault(size = 10, sort = "nomeCaverna") Pageable pageable) {
        return ResponseEntity.ok(service.listar(pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CONSULTA', 'PESQUISADOR', 'ADMINISTRADOR')")
    @Operation(summary = "Buscar caverna por ID", operationId = "buscarCavernaPorId")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Caverna encontrada com sucesso"),
            @ApiResponse(responseCode = "401", description = "Usuário não autenticado"),
            @ApiResponse(responseCode = "404", description = "Caverna não encontrada")
    })
    public ResponseEntity<CavernaResponseDTO> buscarPorId(
            @Parameter(description = "ID da caverna", example = "1", required = true)
            @PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
    @Operation(summary = "Atualizar caverna existente", operationId = "atualizarCaverna")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Caverna atualizada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "401", description = "Usuário não autenticado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Caverna não encontrada"),
            @ApiResponse(responseCode = "409", description = "Código ambiental já utilizado por outra caverna")
    })
    public ResponseEntity<CavernaResponseDTO> atualizar(
            @PathVariable Long id,
            @RequestBody @Valid CavernaRequestDTO dto) {
        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
    @Operation(summary = "Remover caverna existente", operationId = "removerCaverna")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Caverna removida com sucesso"),
            @ApiResponse(responseCode = "401", description = "Usuário não autenticado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Caverna não encontrada"),
            @ApiResponse(responseCode = "409", description = "Caverna possui setores de pesquisa vinculados")
    })
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        service.remover(id);
        return ResponseEntity.noContent().build();
    }
}
