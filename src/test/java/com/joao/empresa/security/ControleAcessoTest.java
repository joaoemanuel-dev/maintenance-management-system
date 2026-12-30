package com.joao.empresa.security;

import com.joao.empresa.model.Manutencao;
import com.joao.empresa.model.Tecnico;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ControleAcessoTest {

    private Manutencao manutencao;

    @BeforeEach
    void setUp() {

        manutencao = mock(Manutencao.class);

        Tecnico tecnico = mock(Tecnico.class);

        when(tecnico.getId()).thenReturn(10);

        when(manutencao.getTecnicoResponsavel())
                .thenReturn(tecnico);
    }

    @Test
    void devePermitirTecnicoResponsavel() {

        Authentication authentication =
                autenticar(10, "TECNICO");

        assertDoesNotThrow(() ->
                ControleAcesso.exigirAcessoManutencao(
                        manutencao,
                        authentication
                )
        );
    }

    @Test
    void deveBloquearOutroTecnico() {

        Authentication authentication =
                autenticar(20, "TECNICO");

        assertThrows(AccessDeniedException.class, () ->

                ControleAcesso.exigirAcessoManutencao(
                        manutencao,
                        authentication
                )
        );
    }

    @Test
    void devePermitirGestor() {

        Authentication authentication =
                autenticar(30, "GESTOR");

        assertDoesNotThrow(() ->
                ControleAcesso.exigirAcessoManutencao(
                        manutencao,
                        authentication
                )
        );
    }

    @Test
    void devePermitirAdministrador() {

        Authentication authentication =
                autenticar(40, "ADMINISTRADOR");

        assertDoesNotThrow(() ->
                ControleAcesso.exigirAcessoManutencao(
                        manutencao,
                        authentication
                )
        );
    }

    private Authentication autenticar(
            Integer id,
            String papel
    ) {

        return new UsernamePasswordAuthenticationToken(
                id.toString(),
                null,
                List.of(
                        new SimpleGrantedAuthority(
                                "ROLE_" + papel
                        )
                )
        );
    }
}
