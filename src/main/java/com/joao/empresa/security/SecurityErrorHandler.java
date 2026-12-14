package com.joao.empresa.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.joao.empresa.dto.error.ErrorResponse;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class SecurityErrorHandler
        implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final ObjectMapper objectMapper;

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException exception
    ) throws IOException {

        response.setHeader("WWW-Authenticate", "Bearer");

        escreverErro(
                request,
                response,
                HttpStatus.UNAUTHORIZED,
                "Autenticação necessária ou token inválido."
        );
    }

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException exception
    ) throws IOException {

        escreverErro(
                request,
                response,
                HttpStatus.FORBIDDEN,
                "Você não possui permissão para esta operação."
        );
    }

    private void escreverErro(
            HttpServletRequest request,
            HttpServletResponse response,
            HttpStatus status,
            String mensagem
    ) throws IOException {

        response.setStatus(status.value());

        response.setContentType(
                MediaType.APPLICATION_JSON_VALUE
        );

        response.setCharacterEncoding("UTF-8");

        ErrorResponse erro = new ErrorResponse(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                mensagem,
                request.getRequestURI()
        );

        objectMapper.writeValue(
                response.getOutputStream(),
                erro
        );
    }
}
