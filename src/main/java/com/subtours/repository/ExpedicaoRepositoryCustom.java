package com.subtours.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.subtours.enums.situacaoExpedicaoEnum;
import com.subtours.model.Expedicao;

public interface ExpedicaoRepositoryCustom {
    List<Expedicao> buscarComFiltros(
            situacaoExpedicaoEnum situacao,
            LocalDateTime dataInicio,
            LocalDateTime dataFim,
            Integer idCaverna,
            BigDecimal orcamentoMinimo);
}
