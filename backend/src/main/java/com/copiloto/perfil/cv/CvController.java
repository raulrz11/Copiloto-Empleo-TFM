package com.copiloto.perfil.cv;

import com.copiloto.perfil.PerfilService;
import com.copiloto.perfil.dto.PerfilPropuesto;
import com.copiloto.perfil.dto.PerfilResponse;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/perfil/cv")
class CvController {

    private final CvService cvService;
    private final PerfilService perfilService;

    CvController(CvService cvService, PerfilService perfilService) {
        this.cvService = cvService;
        this.perfilService = perfilService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    CvResponse subirCv(@AuthenticationPrincipal Jwt jwt, @RequestParam("file") MultipartFile file) throws IOException {
        // Parsemaos el ID del usuario desde el JWT a un Long
        // Pasamos a byte[] el archivo multipartFile para que el servicio pueda procesarlo
        return cvService.upload(Long.valueOf(jwt.getSubject()), file.getBytes());
    }

    @PostMapping("/propuesta")
    PerfilPropuesto generarPropuesta(@AuthenticationPrincipal Jwt jwt) {
        return cvService.generarPropuesta(Long.valueOf(jwt.getSubject()));
    }

    @PostMapping("/propuesta/guardar")
    PerfilResponse guardarPropuesta(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody PerfilPropuesto perfilPropuesto) {
        return perfilService.guardarPropuesta(Long.valueOf(jwt.getSubject()), perfilPropuesto);
    }

}
