package com.joao.empresa.security;

import com.joao.empresa.config.SecurityConfig;
import com.joao.empresa.controller.ManutencaoController;
import com.joao.empresa.service.ManutencaoService;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;

import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verifyNoInteractions;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ManutencaoController.class)
@Import({
        SecurityConfig.class,
        SecurityErrorHandler.class
})
class SecurityRoutesTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ManutencaoService manutencaoService;

    @MockitoBean
    private CustomUserDetailsService userDetailsService;

    @MockitoBean
    private JwtUsuarioConverter jwtUsuarioConverter;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void deveBloquearRequisicaoSemAutenticacao()
            throws Exception {

        mockMvc.perform(
                get("/api/manutencoes")
        ).andExpect(status().isUnauthorized());

        verifyNoInteractions(manutencaoService);
    }

    @Test
    void devePermitirAdministradorConsultarManutencoes()
            throws Exception {

        when(manutencaoService.listar())
                .thenReturn(List.of());

        mockMvc.perform(

                get("/api/manutencoes")

                        .with(jwt().authorities(
                                new SimpleGrantedAuthority(
                                        "ROLE_ADMINISTRADOR"
                                )
                        ))

        ).andExpect(status().isOk());
    }

    @Test
    void deveBloquearTecnicoDeConsultarTodasManutencoes()
            throws Exception {

        mockMvc.perform(

                get("/api/manutencoes")

                        .with(jwt().authorities(
                                new SimpleGrantedAuthority(
                                        "ROLE_TECNICO"
                                )
                        ))

        ).andExpect(status().isForbidden());

        verifyNoInteractions(manutencaoService);
    }

    @Test
    void deveBloquearTecnicoDeConsultarListagemAdministrativa()
            throws Exception {

        mockMvc.perform(

                get("/api/manutencoes/ativas")

                        .with(jwt().authorities(
                                new SimpleGrantedAuthority(
                                        "ROLE_TECNICO"
                                )
                        ))

        ).andExpect(status().isForbidden());

        verifyNoInteractions(manutencaoService);
    }

    @Test
    void devePermitirTecnicoConsultarPropriasManutencoes()
            throws Exception {

        when(manutencaoService.listarMinhas(any()))
                .thenReturn(List.of());

        mockMvc.perform(

                get("/api/manutencoes/minhas")

                        .with(jwt().authorities(
                                new SimpleGrantedAuthority(
                                        "ROLE_TECNICO"
                                )
                        ))

        ).andExpect(status().isOk());
    }

    @Test
    void deveBloquearGestorDeExcluirManutencao()
            throws Exception {

        mockMvc.perform(

                delete("/api/manutencoes/1")

                        .with(jwt().authorities(
                                new SimpleGrantedAuthority(
                                        "ROLE_GESTOR"
                                )
                        ))

        ).andExpect(status().isForbidden());

        verifyNoInteractions(manutencaoService);
    }

    @Test
    void devePermitirAdministradorExcluirManutencao()
            throws Exception {

        mockMvc.perform(

                delete("/api/manutencoes/1")

                        .with(jwt().authorities(
                                new SimpleGrantedAuthority(
                                        "ROLE_ADMINISTRADOR"
                                )
                        ))

        ).andExpect(status().isNoContent());
    }
}
