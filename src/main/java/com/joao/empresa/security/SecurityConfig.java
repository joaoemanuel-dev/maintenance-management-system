package com.joao.empresa.config;

import com.joao.empresa.security.CustomUserDetailsService;
import com.joao.empresa.security.JwtUsuarioConverter;
import com.joao.empresa.security.SecurityErrorHandler;

import jakarta.servlet.DispatcherType;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String ADMIN = "ADMINISTRADOR";
    private static final String GESTOR = "GESTOR";
    private static final String TECNICO = "TECNICO";

    @Bean
    public PasswordEncoder passwordEncoder() {

        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public AuthenticationManager authenticationManager(
            CustomUserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder
    ) {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder);

        return new ProviderManager(provider);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(

            HttpSecurity http,

            JwtUsuarioConverter jwtUsuarioConverter,

            SecurityErrorHandler securityErrorHandler,

            @Value("${app.security.docs-public:false}")
            boolean docsPublic

    ) throws Exception {

        http

                .csrf(AbstractHttpConfigurer::disable)

                .httpBasic(AbstractHttpConfigurer::disable)

                .formLogin(AbstractHttpConfigurer::disable)

                .logout(AbstractHttpConfigurer::disable)

                .requestCache(AbstractHttpConfigurer::disable)

                .sessionManagement(session -> session
                        .sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .exceptionHandling(exception -> exception

                        .authenticationEntryPoint(
                                securityErrorHandler
                        )

                        .accessDeniedHandler(
                                securityErrorHandler
                        )
                )

                .authorizeHttpRequests(auth -> {

                    auth.dispatcherTypeMatchers(
                            DispatcherType.ERROR
                    ).permitAll();

                    // =========================================
                    // SWAGGER - somente quando habilitado
                    // =========================================

                    if (docsPublic) {

                        auth.requestMatchers(
                                HttpMethod.GET,
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**",
                                "/v3/api-docs.yaml"
                        ).permitAll();
                    }

                    // =========================================
                    // AUTENTICAÇÃO
                    // =========================================

                    auth.requestMatchers(
                            HttpMethod.POST,
                            "/api/auth/login"
                    ).permitAll();

                    auth.requestMatchers(
                            HttpMethod.GET,
                            "/api/auth/me"
                    ).hasAnyRole(ADMIN, GESTOR, TECNICO);

                    auth.requestMatchers(
                            HttpMethod.PATCH,
                            "/api/auth/senha"
                    ).hasAnyRole(ADMIN, GESTOR, TECNICO);

                    auth.requestMatchers(
                            HttpMethod.PUT,
                            "/api/auth/usuarios/{id}/senha"
                    ).hasRole(ADMIN);

                    // =========================================
                    // USUÁRIOS
                    // =========================================

                    auth.requestMatchers(
                            HttpMethod.GET,
                            "/api/usuarios",
                            "/api/usuarios/{id}"
                    ).hasAnyRole(ADMIN, GESTOR);

                    auth.requestMatchers(
                            HttpMethod.POST,
                            "/api/usuarios/administradores",
                            "/api/usuarios/gestores",
                            "/api/usuarios/tecnicos"
                    ).hasRole(ADMIN);

                    auth.requestMatchers(
                            HttpMethod.PUT,
                            "/api/usuarios/administradores/{id}",
                            "/api/usuarios/gestores/{id}",
                            "/api/usuarios/tecnicos/{id}"
                    ).hasRole(ADMIN);

                    auth.requestMatchers(
                            HttpMethod.DELETE,
                            "/api/usuarios/{id}"
                    ).hasRole(ADMIN);

                    // =========================================
                    // EMPRESAS
                    // =========================================

                    auth.requestMatchers(
                            HttpMethod.GET,
                            "/api/empresas",
                            "/api/empresas/{id}"
                    ).hasAnyRole(ADMIN, GESTOR);

                    auth.requestMatchers(
                            HttpMethod.POST,
                            "/api/empresas"
                    ).hasRole(ADMIN);

                    auth.requestMatchers(
                            HttpMethod.PUT,
                            "/api/empresas/{id}"
                    ).hasRole(ADMIN);

                    auth.requestMatchers(
                            HttpMethod.DELETE,
                            "/api/empresas/{id}"
                    ).hasRole(ADMIN);

                    // =========================================
                    // EQUIPAMENTOS
                    // =========================================

                    auth.requestMatchers(
                            HttpMethod.GET,
                            "/api/equipamentos",
                            "/api/equipamentos/{id}"
                    ).hasAnyRole(ADMIN, GESTOR);

                    auth.requestMatchers(
                            HttpMethod.POST,
                            "/api/equipamentos"
                    ).hasAnyRole(ADMIN, GESTOR);

                    auth.requestMatchers(
                            HttpMethod.PUT,
                            "/api/equipamentos/{id}"
                    ).hasAnyRole(ADMIN, GESTOR);

                    auth.requestMatchers(
                            HttpMethod.DELETE,
                            "/api/equipamentos/{id}"
                    ).hasRole(ADMIN);

                    // =========================================
                    // MANUTENÇÕES
                    // =========================================

                    auth.requestMatchers(
                            HttpMethod.GET,
                            "/api/manutencoes/minhas"
                    ).hasAnyRole(ADMIN, GESTOR, TECNICO);

                    auth.requestMatchers(
                            HttpMethod.GET,
                            "/api/manutencoes",
                            "/api/manutencoes/ativas",
                            "/api/manutencoes/concluidas",
                            "/api/manutencoes/canceladas",
                            "/api/manutencoes/equipamento/{equipamentoId}",
                            "/api/manutencoes/tecnico/{tecnicoId}"
                    ).hasAnyRole(ADMIN, GESTOR);

                    auth.requestMatchers(
                            HttpMethod.GET,
                            "/api/manutencoes/{id}"
                    ).hasAnyRole(ADMIN, GESTOR, TECNICO);

                    auth.requestMatchers(
                            HttpMethod.POST,
                            "/api/manutencoes"
                    ).hasAnyRole(ADMIN, GESTOR);

                    auth.requestMatchers(
                            HttpMethod.PUT,
                            "/api/manutencoes/{id}"
                    ).hasAnyRole(ADMIN, GESTOR);

                    auth.requestMatchers(
                            HttpMethod.PATCH,
                            "/api/manutencoes/{id}/finalizar"
                    ).hasAnyRole(ADMIN, GESTOR, TECNICO);

                    auth.requestMatchers(
                            HttpMethod.PATCH,
                            "/api/manutencoes/{id}/cancelar"
                    ).hasAnyRole(ADMIN, GESTOR);

                    auth.requestMatchers(
                            HttpMethod.DELETE,
                            "/api/manutencoes/{id}"
                    ).hasRole(ADMIN);

                    // Qualquer rota não prevista será bloqueada.

                    auth.anyRequest().denyAll();

                })

                .oauth2ResourceServer(oauth2 -> oauth2

                        .jwt(jwt -> jwt.jwtAuthenticationConverter(
                                jwtUsuarioConverter
                        ))

                        .authenticationEntryPoint(
                                securityErrorHandler
                        )

                        .accessDeniedHandler(
                                securityErrorHandler
                        )
                );

        return http.build();
    }
}