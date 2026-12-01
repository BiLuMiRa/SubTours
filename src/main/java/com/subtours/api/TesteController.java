package com.subtours.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.subtours.dto.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/teste")
@Tag(name = "Diagnóstico", description = "Rotas auxiliares para demonstrar respostas de erro")
@SecurityRequirement(name = "bearerAuth")
public class TesteController {
    @GetMapping("/404")
    @Operation(summary = "Simular recurso não encontrado")
    @ApiResponses({
            @ApiResponse(responseCode = "404", description = "Recurso não encontrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Token ausente ou inválido",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public void naoEncontrado() {
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Caverna");
    }

    @GetMapping("/409")
    @Operation(summary = "Simular conflito")
    @ApiResponses({
            @ApiResponse(responseCode = "409", description = "Conflito de regra ou integridade",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Token ausente ou inválido",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public void conflito() {
        throw new ResponseStatusException(HttpStatus.CONFLICT, "conflito de teste");
    }

    @GetMapping("/500")
    @Operation(summary = "Simular erro interno")
    @ApiResponses({
            @ApiResponse(responseCode = "500", description = "Erro interno tratado pela API",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Token ausente ou inválido",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public void erroInterno() {
        throw new IllegalStateException("segredo interno");
    }
}
