package com.copiloto.perfil.cv;

import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/perfil/cv")
class CvController {

    private final CvService cvService;

    CvController(CvService cvService) {
        this.cvService = cvService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    CvResponse subirCv(@AuthenticationPrincipal Jwt jwt, @RequestParam("file") MultipartFile file) throws IOException {
        // Parsemaos el ID del usuario desde el JWT a un Long
        // Pasamos a byte[] el archivo multipartFile para que el servicio pueda procesarlo
        return cvService.upload(Long.valueOf(jwt.getSubject()), file.getBytes());
    }
}
