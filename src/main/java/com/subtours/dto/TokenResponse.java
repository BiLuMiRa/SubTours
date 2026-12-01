package com.subtours.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Token de acesso emitido após autenticação bem-sucedida")
public record TokenResponse(
        @Schema(description = "JWT a ser enviado no cabeçalho Authorization")
        String accessToken,
        @Schema(description = "Esquema de autenticação", example = "Bearer")
        String tokenType,
        @Schema(description = "Tempo de validade do token, em segundos", example = "900")
        long expiresIn) {}
