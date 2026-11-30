package com.subtours.controller;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import com.subtours.dto.TokenResponse;
import com.subtours.dto.LoginRequest;
import com.subtours.service.AutenticacaoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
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
}