package com.subtours.service;

import java.time.Instant;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.subtours.dto.LoginRequest;
import com.subtours.dto.TokenResponse;
import com.subtours.repository.UsuarioRepository;

@Service
public class AutenticacaoService {

    private final AuthenticationManager authenticationManager;
    private final JwtEncoder encoder;
    private final UsuarioRepository usuarios;
    private final String issuer;
    private final String audience;
    private final long expiracao;

    public AutenticacaoService(AuthenticationManager authenticationManager, JwtEncoder encoder,
            UsuarioRepository usuarios,
            @Value("${app.jwt.issuer}") String issuer,
            @Value("${app.jwt.audience}") String audience,
            @Value("${app.jwt.expiration-seconds}") long expiracao) {
        this.authenticationManager = authenticationManager;
        this.encoder = encoder;
        this.usuarios = usuarios;
        this.issuer = issuer;
        this.audience = audience;
        this.expiracao = expiracao;
    }

    @Transactional(readOnly = true)
    public TokenResponse autenticar(LoginRequest request) {
        // 1) o Spring autentica (DaoAuthenticationProvider + UserDetailsService + PasswordEncoder)
        authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(request.login(), request.senha()));

        var usuario = usuarios.findByLogin(request.login())
                .orElseThrow(() -> new BadCredentialsException("Credenciais inválidas."));
        if (!usuario.isAtivo()) throw new BadCredentialsException("Credenciais inválidas.");

        // 2) nós montamos as claims e assinamos
        Instant agora = Instant.now();
        var claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .audience(List.of(audience))
                .subject(usuario.getId().toString())
                .issuedAt(agora)
                .expiresAt(agora.plusSeconds(expiracao))
                .claim("login", usuario.getLogin())
                .claim("perfis", usuario.getPerfis().stream().map(Enum::name).sorted().toList())
                .build();
        var header = JwsHeader.with(MacAlgorithm.HS256).type("JWT").build();
        String token = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new TokenResponse(token, "Bearer", expiracao);
    }
}