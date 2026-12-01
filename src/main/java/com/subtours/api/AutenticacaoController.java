package com.subtours.controller;

import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import com.subtours.dto.ErrorResponse;
import com.subtours.dto.TokenResponse;
import com.subtours.dto.LoginRequest;
import com.subtours.dto.UsuarioResponse;
import com.subtours.service.AutenticacaoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticação", description = "Realiza a autenticação e identificação de usuário autenticado")
@RequiredArgsConstructor
public class AutenticacaoController {

    private final AutenticacaoService autenticador;

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest login) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .header(HttpHeaders.PRAGMA, "no-cache")
                .body(autenticador.autenticar(login));
    }

    @GetMapping("/me")
    public ResponseEntity<UsuarioResponse> usuarioAutenticado(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(autenticador.usuarioAutenticado(Long.valueOf(jwt.getSubject())));
    }
}
