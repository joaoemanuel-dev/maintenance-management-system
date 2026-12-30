package com.joao.empresa.security;

import com.joao.empresa.model.Usuario;
import com.joao.empresa.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtUsuarioConverter
        implements Converter<Jwt, AbstractAuthenticationToken> {

    private final UsuarioRepository usuarioRepository;

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {

        Integer id;

        try {
            id = Integer.valueOf(jwt.getSubject());
        } catch (NumberFormatException e) {
            throw tokenInvalido();
        }

        String versao = jwt.getClaimAsString("ver");

        Usuario usuario = usuarioRepository.findById(id)

                .filter(u -> u.getSenhaHash() != null)

                .filter(u -> versao != null
                        && versao.equals(u.getVersaoCredencial()))

                .orElseThrow(this::tokenInvalido);

        return new JwtAuthenticationToken(

                jwt,

                List.of(
                        new SimpleGrantedAuthority(
                                "ROLE_" + usuario.getTipo().name()
                        )
                ),

                usuario.getId().toString()
        );
    }

    private OAuth2AuthenticationException tokenInvalido() {

        return new OAuth2AuthenticationException(
                new OAuth2Error("invalid_token")
        );
    }
}
