package com.subtours.security;

import java.util.List;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.subtours.model.Usuario;
import com.subtours.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class JwtUsuarioConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private final UsuarioRepository repository;

    @Override
    @Transactional(readOnly = true)
    public AbstractAuthenticationToken convert(Jwt jwt) {
        try {
            // o id do usuário foi colocado no subject (sub) do token
            Usuario usuario = repository.findById(Long.valueOf(jwt.getSubject()))
                    .orElseThrow(this::invalido);
            if (!usuario.isAtivo()) throw invalido();

            List<SimpleGrantedAuthority> authorities = usuario.getPerfis().stream()
                    .map(p -> new SimpleGrantedAuthority("ROLE_" + p.name())).toList();
            return new JwtAuthenticationToken(jwt, authorities, usuario.getLogin());
        } catch (NumberFormatException ex) {
            throw invalido();
        }
    }

    private OAuth2AuthenticationException invalido() {
        return new OAuth2AuthenticationException(new OAuth2Error("invalid_token"));
    }
}