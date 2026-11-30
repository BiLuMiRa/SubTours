package com.subtours.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.subtours.enums.situacaoExpedicaoEnum;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExpedicaoResponseDTO {

    private Long idExped;
    private String codExped;
    private String titulo;
    private String objetivo;
    private LocalDateTime inicio;
    private LocalDateTime termino;
    private BigDecimal orcamento;
    private BigDecimal custo;
    private Integer qntdParticip;
    private situacaoExpedicaoEnum situacao;
    private Boolean cancelEmerg;

    private Long idCaverna; 
    private String nomeCaverna;

    private boolean possuiPlanoSeguranca;
    private boolean possuiAutorizacaoAmbiental;
    private boolean possuiRelatorio;
}