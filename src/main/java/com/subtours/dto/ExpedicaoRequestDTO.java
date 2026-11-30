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

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data 
public class ExpedicaoRequestDTO {

    @NotBlank(message = "O código da expedição é obrigatório")
    @Size(max = 14, message = "O tamanho máximo para o código da expedição é 14")
    private String codExped;

    private String titulo;

    private String objetivo;

    @NotNull(message = "A data/hora de início da expedição é obrigatória")
    private LocalDateTime inicio;

    @NotNull(message = "A data/hora de término da expedição é obrigatória")
    private LocalDateTime termino;

    @NotNull(message = "O valor do orçamento da expedição é obrigatório")
    @PositiveOrZero(message = "O valor do orçamento da expedição não pode ser negativo")
    private BigDecimal orcamento;

    @NotNull(message = "O custo é obrigatório")
    @PositiveOrZero(message = "O custo não pode ser negativo")
    private BigDecimal custo;

    @NotNull(message = "A quantidade de participantes é obrigatória")
    @Min(value = 1, message = "A expedição deve ter pelo menos 1 participante")
    private Integer qntdParticip;

    @NotNull(message = "A situação da expedição é obrigatória")
    private situacaoExpedicaoEnum situacao;

    @NotNull(message = "Informe se houve cancelamento de emergência")
    private Boolean cancelEmerg = false;

    @NotNull(message = "O ID da caverna é obrigatório")
    private Long idCaverna;

    private PlanoSeguranca planoSeguranca;

    private AutorizacaoAmbiental autorizAmbiental;

    private Relatorio relatorio;
}
