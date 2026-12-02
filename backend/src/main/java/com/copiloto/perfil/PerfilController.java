package com.copiloto.perfil;

import com.copiloto.perfil.dto.PerfilRequest;
import com.copiloto.perfil.dto.PerfilResponse;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.Objects;

@RestController
@RequestMapping("/api/perfil")
class PerfilController {

    private final PerfilService perfilService;

    PerfilController(PerfilService perfilService) {
        this.perfilService = perfilService;
    }

    @GetMapping
    PerfilResponse obtener(@AuthenticationPrincipal Jwt jwt){
        return perfilService.findByUsuarioId(usuarioId(jwt));
    }

    @PutMapping
    PerfilResponse actualizar(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody PerfilRequest request){
        return perfilService.update(usuarioId(jwt), request);
    }

    // Metodo privado para obtener el ID del usuario desde el JWT
    private Long usuarioId(Jwt jwt) {
        return Long.valueOf(Objects.requireNonNull(jwt.getSubject()));
    }
}
