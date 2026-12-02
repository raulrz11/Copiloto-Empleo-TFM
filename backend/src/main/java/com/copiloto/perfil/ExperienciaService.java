package com.copiloto.perfil;

import com.copiloto.perfil.dto.ExperienciaRequest;
import com.copiloto.perfil.dto.ExperienciaResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
class ExperienciaService {

    private final ExperienciaRepository experienciaRepository;
    private final PerfilService perfilService;

    ExperienciaService(ExperienciaRepository experienciaRepository, PerfilService perfilService) {
        this.experienciaRepository = experienciaRepository;
        this.perfilService = perfilService;
    }

    @Transactional(readOnly = true)
    List<ExperienciaResponse> findAll(Long usuarioId) {
        Perfil perfil = perfilService.buscar(usuarioId);

        return experienciaRepository.findByPerfilIdOrderByFechaInicioDesc(perfil.getId())
                .stream()
                .map(PerfilMapper::experiencia)
                .toList();
    }

    @Transactional(readOnly = true)
    ExperienciaResponse findById(Long usuarioId, Long id) {
        return PerfilMapper.experiencia(buscar(usuarioId, id));
    }

    @Transactional
    ExperienciaResponse save(Long usuarioId, ExperienciaRequest experienciaRequest) {
        Perfil perfil = perfilService.buscar(usuarioId);
        Experiencia experiencia = Experiencia.builder()
                .perfil(perfil)
                .tipo(experienciaRequest.tipo())
                .titulo(experienciaRequest.titulo())
                .organizacion(experienciaRequest.organizacion())
                .url(experienciaRequest.url())
                .fechaInicio(experienciaRequest.fechaInicio())
                .fechaFin(experienciaRequest.fechaFin())
                .descripcion(experienciaRequest.descripcion())
                .habilidades(experienciaRequest.habilidades())
                .build();

        return PerfilMapper.experiencia(experienciaRepository.save(experiencia));
    }

    @Transactional
    ExperienciaResponse update(Long usuarioId, Long id, ExperienciaRequest request) {
        Experiencia experiencia = buscar(usuarioId, id);

        experiencia.actualizar(
                request.tipo(),
                request.titulo(),
                request.organizacion(),
                request.url(),
                request.fechaInicio(),
                request.fechaFin(),
                request.descripcion(),
                request.habilidades()
        );

        return PerfilMapper.experiencia(experiencia);
    }

    @Transactional
    void delete(Long usuarioId, Long id) {
        experienciaRepository.delete(buscar(usuarioId, id));
    }

    private Experiencia buscar(Long usuarioId, Long id) {
        Perfil perfil = perfilService.buscar(usuarioId);
        return experienciaRepository.findByIdAndPerfilId(id, perfil.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Experiencia no encontrada"));
    }
}
