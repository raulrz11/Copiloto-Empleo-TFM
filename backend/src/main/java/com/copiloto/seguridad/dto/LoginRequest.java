package com.copiloto.seguridad.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "El email es obligatorio")
        @Email(message = "Introduce un email valido")
        String email,
        @NotBlank(message = "La contraseña es obligatoria")
        String password
) {
}
