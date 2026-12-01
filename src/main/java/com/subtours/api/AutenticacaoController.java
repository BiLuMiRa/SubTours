package com.subtours.api;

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
    @Operation(summary = "Autenticar usuário", operationId = "autenticarUsuario",
            description = "Valida as credenciais e retorna um token JWT para acessar as rotas protegidas.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Autenticação realizada; token retornado"),
            @ApiResponse(responseCode = "400", description = "Dados de entrada inválidos"),
            @ApiResponse(responseCode = "401", description = "Usuário ou senha inválidos")
    })
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest login) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .header(HttpHeaders.PRAGMA, "no-cache")
                .body(autenticador.autenticar(login));
    }
}
