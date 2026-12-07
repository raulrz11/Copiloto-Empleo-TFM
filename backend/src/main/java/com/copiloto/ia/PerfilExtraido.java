package com.copiloto.ia;

import java.util.List;

public record PerfilExtraido(
        String titulo,
        String resumen,
        List<ExperienciaExtraida> experiencias,
        List<String> habilidades
) {
    public record ExperienciaExtraida(
            String tipo,
            String titulo,
            String organizacion,
            String fechaInicio,
            String fechaFin,
            String descripcion,
            List<String> habilidades
    ){}
}
