package com.copiloto.perfil;

import com.copiloto.perfil.dto.ExperienciaRequest;
import com.copiloto.perfil.dto.ExperienciaResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/api/perfil/experiencias")
class ExperienciaController {

    private final ExperienciaService experienciaService;

    ExperienciaController(ExperienciaService experienciaService) {
        this.experienciaService = experienciaService;
    }

    @GetMapping
    List<ExperienciaResponse> listar(@AuthenticationPrincipal Jwt jwt){
        return experienciaService.findAll(usuarioId(jwt));
    }

    @GetMapping("/{id}")
    ExperienciaResponse obtener(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id){
        return experienciaService.findById(usuarioId(jwt), id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ExperienciaResponse crear(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ExperienciaRequest request){
        return experienciaService.save(usuarioId(jwt), request);
    }

    @PutMapping("/{id}")
    ExperienciaResponse actualizar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id, @Valid @RequestBody ExperienciaRequest request) {
        return experienciaService.update(usuarioId(jwt), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void eliminar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        experienciaService.delete(usuarioId(jwt), id);
    }

    // Metodo privado para obtener el ID del usuario desde el JWT
    private Long usuarioId(Jwt jwt) {
        return Long.valueOf(Objects.requireNonNull(jwt.getSubject()));
    }
}
