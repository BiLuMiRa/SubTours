package com.subtours.dto;

import java.util.Set;

import com.subtours.enums.perfilEnum;

public record UsuarioResponse(
        Long id,
        String login,
        boolean ativo,
        Set<perfilEnum> perfis) {
}
