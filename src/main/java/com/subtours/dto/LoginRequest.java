package com.subtours.dto;

import jakarta.validation.constraints.*;

public record LoginRequest(
        @NotBlank @Size(max = 100) String login,
        @NotBlank @Size(max = 64) String senha) {}