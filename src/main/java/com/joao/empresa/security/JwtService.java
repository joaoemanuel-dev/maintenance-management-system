package com.joao.empresa.security;

import com.joao.empresa.dto.auth.LoginResponse;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class JwtService {

    private final JwtEncoder jwtEncoder;

    @Value("${app.security.jwt.issuer}")
    private String issuer;

    private static final long EXPIRACAO = 3600L;

    public LoginResponse gerarToken(UsuarioPrincipal usuario) {

        Instant agora = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()

                .issuer(issuer)

                .subject(usuario.getId().toString())

                .audience(List.of("maintenance-api"))

                .issuedAt(agora)

                .expiresAt(agora.plusSeconds(EXPIRACAO))

                .claim("ver", usuario.getVersaoCredencial())

                .build();

        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .build();

        String token = jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();

        return new LoginResponse(
                token,
                "Bearer",
                EXPIRACAO
        );
    }
}
