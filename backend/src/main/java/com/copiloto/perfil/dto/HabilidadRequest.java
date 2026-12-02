package com.copiloto.perfil.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record HabilidadRequest(
        @NotBlank @Size(max = 100) String nombre
) {
}
