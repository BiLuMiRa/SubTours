package com.subtours.exception;

import java.time.Instant;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Formato único de erro da API. "campos" só aparece em erros de validação. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
        Instant instante,
        int status,
        String erro,
        String mensagem,
        String caminho,
        List<CampoErro> campos) {

    public record CampoErro(String campo, String mensagem) {
    }
} 
