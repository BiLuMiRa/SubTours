package com.subtours.dto.Caverna;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record CavernaRequestDTO(
        @NotBlank(message = "O nome da caverna é obrigatório")
        @Size(max = 255, message = "O nome da caverna deve ter no máximo 255 caracteres")
        String nomeCaverna,

        @NotBlank(message = "O código de cadastro ambiental é obrigatório")
        @Size(max = 6, message = "O código de cadastro ambiental deve ter no máximo 6 caracteres")
        String codCadAmbiental,

        @NotBlank(message = "O município é obrigatório")
        @Size(max = 25, message = "O município deve ter no máximo 25 caracteres")
        String municipio,

        @NotBlank(message = "A UF é obrigatória")
        @Size(max = 2, message = "A UF deve ter no máximo 2 caracteres")
        String uf,

        @Digits(integer = 6, fraction = 2)
        BigDecimal altitude,

        @NotNull(message = "A data da última inspeção é obrigatória")
        @PastOrPresent(message = "A data da última inspeção não pode ser futura")
        LocalDate ultimaInsp,

        @NotNull(message = "O indicador de acesso é obrigatório")
        Boolean indAcesso,

        @PositiveOrZero(message = "A extensão deve ser maior ou igual a zero")
        @Digits(integer = 12, fraction = 3,
                message = "A extensão deve ter no máximo 12 caracteres e 3 casas decimais")
        BigDecimal extensao,

        @Valid
        @NotNull(message = "A localização é obrigatória")
        LocalizacaoDTO localizacao) {
}
