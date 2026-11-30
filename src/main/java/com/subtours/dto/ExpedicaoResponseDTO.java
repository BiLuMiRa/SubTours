package com.subtours.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.subtours.enums.situacaoExpedicaoEnum;
import com.subtours.model.AutorizacaoAmbiental;
import com.subtours.model.Caverna;
import com.subtours.model.ColetaCientifica;
import com.subtours.model.Participacao;
import com.subtours.model.PlanoSeguranca;
import com.subtours.model.Relatorio;
import com.subtours.model.UtilizacaoEquipamento;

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

    private Boolean cancelEmerg = false;

    private Caverna caverna;

    private PlanoSeguranca planoSeguranca;

    private AutorizacaoAmbiental autorizAmbiental;

    private Relatorio relatorio;

    private List<Participacao> participacoes = new ArrayList<>();

    private List<ColetaCientifica> coletasCientificas = new ArrayList<>();

    private List<UtilizacaoEquipamento> utilizacoes = new ArrayList<>();
}
