package com.joao.empresa.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// credenciais enviadas pelo cliente durante o login em formato JSON
public record LoginRequest(

        @NotBlank
        @Email
        @Size(max = 150)
        String email,

        @NotBlank
        @Size(max = 72)
        String senha

) {
}
