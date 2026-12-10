package com.joao.empresa.service;

import com.joao.empresa.dto.auth.LoginRequest;
import com.joao.empresa.dto.auth.LoginResponse;
import com.joao.empresa.security.JwtService;
import com.joao.empresa.security.UsuarioPrincipal;
import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public LoginResponse login(LoginRequest request) {

        if (request.senha().getBytes(
                StandardCharsets.UTF_8).length > 72) {

            throw new BadCredentialsException(
                    "Credenciais inválidas."
            );
        }

        Authentication authentication =
                authenticationManager.authenticate(

                        new UsernamePasswordAuthenticationToken(
                                request.email(),
                                request.senha()
                        )
                );

        UsuarioPrincipal usuario =
                (UsuarioPrincipal) authentication.getPrincipal();

        return jwtService.gerarToken(usuario);
    }
}
