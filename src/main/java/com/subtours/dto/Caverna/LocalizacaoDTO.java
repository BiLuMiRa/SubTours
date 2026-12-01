package com.subtours.dto.Caverna;

import java.math.BigDecimal;

import com.subtours.enums.datumGeodesicoEnum;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record LocalizacaoDTO(
    @NotNull(message = "A latitude é obrigatória")
    @DecimalMin(value = "-90.0", message = "A latitude mínima é de -90.0°")
    @DecimalMax(value  = "30.0", message = "A latitude máxima é de 90.0°")
    BigDecimal latitude,

    @NotNull(message = "A longitude é obrigatória")
    @DecimalMin(value = "-180.0", message = "A longitude mínima é de -180.0°")
    @DecimalMax(value = "180.0", message = "A longitude máxima é de 180°")
    BigDecimal longitude,

    @NotNull(message = "Datum geodésico é obrigatório")
    datumGeodesicoEnum datum

) {}
