package com.subtours.dto.Caverna;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CavernaResponseDTO(
    Long idCaverna,
    String nomeCaverna,
    String codCadAmbiental,
    String municipio,
    String uf,
    BigDecimal altitude,
    LocalDate ultimaInsp,
    Boolean indAcesso,
    BigDecimal extensao,
    LocalizacaoDTO localizacao
) {}
