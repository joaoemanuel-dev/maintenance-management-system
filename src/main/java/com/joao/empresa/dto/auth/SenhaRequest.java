package com.joao.empresa.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SenhaRequest(

        @NotBlank
        @Size(min = 12, max = 72)
        String senha

) {
}