package com.joao.empresa.controller;

import com.joao.empresa.dto.auth.*;
import com.joao.empresa.dto.usuario.UsuarioResponse;
import com.joao.empresa.service.AuthService;
import com.joao.empresa.service.CredencialService;
import com.joao.empresa.service.UsuarioService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(
        name = "Autenticação e Credenciais",
        description = "Operações de autenticação, identificação do usuário e gerenciamento de credenciais de acesso."
)
public class AuthController {

    private final AuthService authService;
    private final CredencialService credencialService;
    private final UsuarioService usuarioService;

    @Operation(
            summary = "Autenticar usuário",
            description = "Valida o e-mail e a senha do usuário e retorna um token JWT para acesso aos recursos protegidos da API. Não exige autenticação prévia."
    )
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

    @Operation(
            summary = "Consultar usuário autenticado",
            description = "Retorna os dados do usuário identificado pelo token JWT enviado na requisição. Disponível para administradores, gestores e técnicos."
    )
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

    @Operation(
            summary = "Alterar própria senha",
            description = "Permite que o usuário autenticado altere sua própria senha mediante a confirmação da senha atual."
    )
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

    @Operation(
            summary = "Definir senha de um usuário",
            description = "Permite cadastrar ou redefinir a senha de um usuário a partir do seu identificador. Operação exclusiva para administradores."
    )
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