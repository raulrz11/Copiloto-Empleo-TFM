package com.copiloto.perfil.dto;

import jakarta.validation.constraints.Size;

public record PerfilRequest(
        @Size(max = 150) String titulo,
        @Size(max = 5000) String resumen
) {
}
