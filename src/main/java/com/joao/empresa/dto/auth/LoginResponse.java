package com.joao.empresa.dto.auth;

// dados JSON devolvidos ao cliente após uma autenticação bem-sucedida
public record LoginResponse(

        String accessToken,
        String tokenType,
        long expiresIn

) {
}

// Nesse caso, o token terá uma duração de 900 segundos, ou seja, 15 minutos.
