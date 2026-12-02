package com.copiloto.perfil.dto;

import com.copiloto.perfil.TipoExperiencia;

import java.time.LocalDate;
import java.util.List;

public record ExperienciaResponse(
        Long id,
        TipoExperiencia tipo,
        String titulo,
        String organizacion,
        String url,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        String descripcion,
        List<String> habilidades
) {
}
