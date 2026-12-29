package com.copiloto.perfil.dto;

import java.util.List;

public record PerfilResponse(
        String titulo,
        String resumen,
        boolean tieneCv,
        List<ExperienciaResponse> experiencias,
        List<HabilidadResponse> habilidades
) {
}
