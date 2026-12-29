package com.copiloto.perfil.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record PerfilPropuesto(
        @Size(max = 150, message = "El título no puede tener más de {max} caracteres")
        String titulo,

        @Size(max = 5000, message = "El resumen no puede tener más de {max} caracteres")
        String resumen,

        @Size(max = 50, message = "La propuesta no puede tener más de {max} experiencias")
        List<@Valid ExperienciaRequest> experiencias,

        @Size(max = 100, message = "La propuesta no puede tener más de {max} habilidades")
        List<@NotBlank(message = "Las habilidades no pueden estar vacías")
        @Size(max = 100, message = "Cada habilidad no puede superar los {max} caracteres") String> habilidades
) {
}
