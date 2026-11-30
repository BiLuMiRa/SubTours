package com.subtours.exception;

/** Conflito de unicidade, integridade ou regra de estado (HTTP 409). */
public class ConflitoException extends RuntimeException {
    public ConflitoException(String mensagem) {
        super(mensagem);
    }
}