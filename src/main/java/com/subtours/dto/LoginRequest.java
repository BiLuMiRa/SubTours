package com.subtours.dto;

import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Credenciais usadas para autenticar um usuário")
public record LoginRequest(
        @Schema(description = "Login cadastrado no sistema", example = "admin")
        @NotBlank @Size(max = 100) String login,
        @Schema(description = "Senha do usuário", format = "password", accessMode = Schema.AccessMode.WRITE_ONLY)
        @NotBlank @Size(max = 64) String senha) {}
