package com.joao.empresa.config;

import com.joao.empresa.service.CredencialService;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class AdminInitializer {

    @Bean
    public ApplicationRunner inicializarAdmin(

            CredencialService credencialService,

            @Value("${app.security.admin.email:}")
            String email,

            @Value("${app.security.admin.password:}")
            String senha

    ) {

        return args -> {

            if (email.isBlank() && senha.isBlank()) {
                return;
            }

            if (email.isBlank() || senha.isBlank()) {

                throw new IllegalStateException(
                        "Informe o e-mail e a senha inicial do administrador."
                );
            }

            credencialService.inicializarAdministrador(
                    email,
                    senha
            );

            log.info(
                    "Inicialização administrativa verificada."
            );
        };
    }
}
