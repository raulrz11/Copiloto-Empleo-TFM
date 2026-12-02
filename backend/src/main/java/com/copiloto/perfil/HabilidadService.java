package com.copiloto.perfil;

import com.copiloto.perfil.dto.HabilidadRequest;
import com.copiloto.perfil.dto.HabilidadResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
class HabilidadService {

    private final HabilidadRepository habilidadRepository;
    private final PerfilService perfilService;

    HabilidadService(HabilidadRepository habilidadRepository, PerfilService perfilService) {
        this.habilidadRepository = habilidadRepository;
        this.perfilService = perfilService;
    }

    @Transactional(readOnly = true)
    List<HabilidadResponse> findAll(Long usuarioId){
        Perfil perfil = perfilService.buscar(usuarioId);

        return habilidadRepository.findByPerfilIdOrderByNombreAsc(perfil.getId())
                .stream()
                .map(PerfilMapper::habilidad)
                .toList();
    }

    @Transactional
    HabilidadResponse save(Long usuarioId, HabilidadRequest request) {
        Perfil perfil = perfilService.buscar(usuarioId);
        String nombre = request.nombre().trim();
        if(habilidadRepository.existsByPerfilIdAndNombreIgnoreCase(perfil.getId(), request.nombre())){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya tienes la habilidad " + request.nombre() + " en tu perfil");
        }

        return PerfilMapper.habilidad(habilidadRepository.save(new Habilidad(perfil, nombre)));
    }

    @Transactional
    void delete(Long usuarioId, Long habilidadId) {
        Perfil perfil = perfilService.buscar(usuarioId);
        Habilidad habilidad = habilidadRepository.findByIdAndPerfilId(habilidadId, perfil.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Habilidad no encontrada"));
        habilidadRepository.delete(habilidad);
    }
}
