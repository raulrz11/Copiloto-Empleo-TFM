package com.copiloto.perfil;

import com.copiloto.perfil.dto.HabilidadRequest;
import com.copiloto.perfil.dto.HabilidadResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/api/perfil/habilidades")
class HabilidadController {

    private final HabilidadService habilidadService;

    HabilidadController(HabilidadService habilidadService) {
        this.habilidadService = habilidadService;
    }

    @GetMapping
    List<HabilidadResponse> listar(@AuthenticationPrincipal Jwt jwt){
        return habilidadService.findAll(usuarioId(jwt));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    HabilidadResponse crear(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody HabilidadRequest request) {
        return habilidadService.save(usuarioId(jwt), request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void eliminar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        habilidadService.delete(usuarioId(jwt), id);
    }

    // Metodo privado para obtener el ID del usuario desde el JWT
    private Long usuarioId(Jwt jwt) {
        return Long.valueOf(Objects.requireNonNull(jwt.getSubject()));
    }
}
