package com.joao.empresa.security;

import com.joao.empresa.model.Tecnico;
import com.joao.empresa.repository.UsuarioRepository;

import org.junit.jupiter.api.Test;

import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JwtUsuarioConverterTest {

    private final UsuarioRepository repository =
            mock(UsuarioRepository.class);

    private final JwtUsuarioConverter converter =
            new JwtUsuarioConverter(repository);

    @Test
    void deveRejeitarTokenDeUsuarioExcluido() {

        when(repository.findById(10))
                .thenReturn(Optional.empty());

        assertThrows(
                OAuth2AuthenticationException.class,
                () -> converter.convert(criarJwt("versao-1"))
        );
    }

    @Test
    void deveRejeitarTokenAposAlteracaoDeSenha() {

        Tecnico tecnico = mock(Tecnico.class);

        when(tecnico.getSenhaHash()).thenReturn("hash");

        when(tecnico.getVersaoCredencial())
                .thenReturn("versao-2");

        when(repository.findById(10))
                .thenReturn(Optional.of(tecnico));

        assertThrows(
                OAuth2AuthenticationException.class,
                () -> converter.convert(criarJwt("versao-1"))
        );
    }

    private Jwt criarJwt(String versao) {

        return Jwt.withTokenValue("token-de-teste")
                .header("alg", "HS256")
                .subject("10")
                .claim("ver", versao)
                .build();
    }
}
