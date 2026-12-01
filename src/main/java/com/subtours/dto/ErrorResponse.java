package com.subtours.dto;

import java.time.Instant;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

/** Formato único de erro da API. "campos" só aparece em erros de validação. */
@Schema(description = "Formato padronizado de erro retornado pela API")
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
        @Schema(description = "Instante em que ocorreu o erro")
        Instant instante,
        @Schema(description = "Código HTTP", example = "401")
        int status,
        @Schema(description = "Nome do status HTTP", example = "Unauthorized")
        String erro,
        @Schema(description = "Descrição do erro")
        String mensagem,
        @Schema(description = "Caminho da requisição que gerou o erro", example = "/api/auth/login")
        String caminho,
        @Schema(description = "Detalhes por campo, presente em erros de validação")
        List<CampoErro> campos) {

    @Schema(description = "Erro de validação associado a um campo")
    public record CampoErro(String campo, String mensagem) {
    }
}
