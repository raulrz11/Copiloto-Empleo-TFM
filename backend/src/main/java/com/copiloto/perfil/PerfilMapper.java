package com.copiloto.perfil;

import com.copiloto.perfil.dto.ExperienciaResponse;
import com.copiloto.perfil.dto.HabilidadResponse;
import com.copiloto.perfil.dto.PerfilResponse;

import java.util.List;

// Metodos estaticos porque no necesitamos instanciar la clase para usarla, y es una buena práctica para clases utilitarias
// El mapper convierte de entidad a DTO (lo que sale hacia el frontend). Lo que entra se aplica a través de la propia entidad (builder para crear, actualizar para modificar), por eso no hay toEntity

final class PerfilMapper {

    private PerfilMapper() {
    }

    static PerfilResponse perfil(Perfil perfil, List<Experiencia> experiencias, List<Habilidad> habilidades) {
        return new PerfilResponse(
                perfil.getTitulo(),
                perfil.getResumen(),
                // Es true si el CV no es null y no está en blanco
                perfil.getCvTexto() != null && !perfil.getCvTexto().isBlank(),
                experiencias.stream().map(PerfilMapper::experiencia).toList(),
                habilidades.stream().map(PerfilMapper::habilidad).toList()

        );
    }

    static ExperienciaResponse experiencia(Experiencia experiencia) {
        return new ExperienciaResponse(
                experiencia.getId(),
                experiencia.getTipo(),
                experiencia.getTitulo(),
                experiencia.getOrganizacion(),
                experiencia.getUrl(),
                experiencia.getFechaInicio(),
                experiencia.getFechaFin(),
                experiencia.getDescripcion(),
                // Copia defensiva de la lista de habilidades para evitar modificaciones externas
                // Cuando cambiemos a relacion ManyToMany, la linea sera: experiencia.getHabilidades().stream().map(PerfilMapper::habilidad).toList()
                List.copyOf(experiencia.getHabilidades())
        );
    }

    static HabilidadResponse habilidad(Habilidad habilidad) {
        return new HabilidadResponse(
                habilidad.getId(),
                habilidad.getNombre()
        );
    }
}
