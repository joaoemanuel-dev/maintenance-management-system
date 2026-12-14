package com.joao.empresa.security;

import com.joao.empresa.model.Manutencao;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;

import java.util.Objects;

public final class ControleAcesso {

    private ControleAcesso() {
    }

    public static Integer usuarioId(
            Authentication authentication
    ) {

        if (authentication == null
                || !authentication.isAuthenticated()) {

            throw new AccessDeniedException(
                    "Usuário não autenticado."
            );
        }

        return Integer.valueOf(authentication.getName());
    }

    public static boolean possuiPapel(
            Authentication authentication,
            String papel
    ) {

        return authentication != null
                && authentication.isAuthenticated()
                && authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority()
                                .equals("ROLE_" + papel)
                );
    }

    public static void exigirAcessoManutencao(
            Manutencao manutencao,
            Authentication authentication
    ) {

        if (possuiPapel(authentication, "ADMINISTRADOR")
                || possuiPapel(authentication, "GESTOR")) {

            return;
        }

        if (possuiPapel(authentication, "TECNICO")

                && Objects.equals(
                usuarioId(authentication),
                manutencao.getTecnicoResponsavel().getId()
        )) {

            return;
        }

        throw new AccessDeniedException(
                "Você não possui acesso a esta manutenção."
        );
    }
}
