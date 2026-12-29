package com.copiloto.perfil.dto;

import jakarta.validation.constraints.Size;

public record PerfilRequest(
        @Size(max = 150, message = "El titulo no puede tener mas de {max} caracteres") String titulo,
        @Size(max = 5000, message = "El resumen no puede tener mas de {max} caracteres") String resumen
) {
}
