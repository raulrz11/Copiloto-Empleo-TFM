package com.copiloto.perfil.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record PerfilPropuesto(
        @Size(max = 150) String titulo,
        @Size(max = 5000) String resumen,
        @Size(max = 50) List<@Valid ExperienciaRequest> experiencias,
        @Size(max = 100) List<@NotBlank @Size(max = 100) String> habilidades
) {
}
