package com.joao.empresa.controller;

import com.joao.empresa.dto.auth.*;
import com.joao.empresa.dto.usuario.UsuarioResponse;
import com.joao.empresa.service.AuthService;
import com.joao.empresa.service.CredencialService;
import com.joao.empresa.service.UsuarioService;

import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final CredencialService credencialService;
    private final UsuarioService usuarioService;

    @SecurityRequirements
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request
    ) {

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .header("Pragma", "no-cache")
                .body(authService.login(request));
    }

    @GetMapping("/me")
    public ResponseEntity<UsuarioResponse> me(
            @AuthenticationPrincipal Jwt jwt
    ) {

        Integer id = Integer.valueOf(jwt.getSubject());

        return ResponseEntity.ok(
                UsuarioResponse.from(
                        usuarioService.buscarPorId(id)
                )
        );
    }

    @PatchMapping("/senha")
    public ResponseEntity<Void> alterarSenha(

            @AuthenticationPrincipal Jwt jwt,

            @Valid @RequestBody AlterarSenhaRequest request
    ) {

        Integer id = Integer.valueOf(jwt.getSubject());

        credencialService.alterarPropriaSenha(
                id,
                request.senhaAtual(),
                request.novaSenha()
        );

        return ResponseEntity.noContent().build();
    }

    @PutMapping("/usuarios/{id}/senha")
    public ResponseEntity<Void> definirSenha(

            @PathVariable Integer id,

            @Valid @RequestBody SenhaRequest request
    ) {

        credencialService.definirSenha(
                id,
                request.senha()
        );

        return ResponseEntity.noContent().build();
    }
}
