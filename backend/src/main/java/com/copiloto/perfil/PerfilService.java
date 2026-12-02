package com.copiloto.perfil;

import com.copiloto.perfil.dto.PerfilRequest;
import com.copiloto.perfil.dto.PerfilResponse;
import com.copiloto.seguridad.UsuarioRegistradoEvent;
import org.springframework.context.event.EventListener;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
class PerfilService {

    private final PerfilRepository perfilRepository;
    private final ExperienciaRepository experienciaRepository;
    private final HabilidadRepository habilidadRepository;

    PerfilService(PerfilRepository perfilRepository, ExperienciaRepository experienciaRepository, HabilidadRepository habilidadRepository) {
        this.perfilRepository = perfilRepository;
        this.experienciaRepository = experienciaRepository;
        this.habilidadRepository = habilidadRepository;
    }

    @Transactional(readOnly = true)
    PerfilResponse findByUsuarioId(Long usuarioId) {
        Perfil perfil = buscar(usuarioId);

        return toResponse(perfil);
    }

    // Usamos un evento para crear el perfil automáticamente cuando se registra un nuevo usuario
    @EventListener
    @Transactional
    void save(UsuarioRegistradoEvent event) {
        perfilRepository.save(new Perfil(event.usuarioId()));
    }

    @Transactional
    PerfilResponse update(Long usuarioId, PerfilRequest perfilRequest) {
        Perfil perfil = buscar(usuarioId);

        perfil.actualizarDatos(perfilRequest.titulo(), perfilRequest.resumen());

        return toResponse(perfil);
    }

    /*------------------------Metodos auxiliares y repeticion de codigo------------------------*/

    Perfil buscar(Long usuarioId) {
        return perfilRepository.findByUsuarioId(usuarioId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Perfil no encontrado"));
    }

    private PerfilResponse toResponse(Perfil perfil) {
        return PerfilMapper.perfil(
                perfil,
                experienciaRepository.findByPerfilIdOrderByFechaInicioDesc(perfil.getId()),
                habilidadRepository.findByPerfilIdOrderByNombreAsc(perfil.getId())

        );
    }
}
