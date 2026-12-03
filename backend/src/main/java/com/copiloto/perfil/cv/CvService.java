package com.copiloto.perfil.cv;

import com.copiloto.perfil.PerfilService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class CvService {

    private static final int VISTA_PREVIA_MAX_LENGTH = 500; // Longitud máxima para la vista previa del CV

    private final ExtractorTextoPdf extractor;
    private final PerfilService perfilService;

    CvService(ExtractorTextoPdf extractor, PerfilService perfilService) {
        this.extractor = extractor;
        this.perfilService = perfilService;
    }

    /**
     * Extrae el texto del PDF y lo guarda en el perfil.
     *
     * Sin @Transactional a propósito: la lectura del PDF se hace fuera de la
     * transacción, y el guardado se delega en PerfilService.guardarTextoCv,
     * que abre su propia transacción solo durante el instante en que escribe.
     */
    CvResponse upload(Long usuarioId, byte[] file) {
        String textoExtraido = extractor.extractTextFromPdf(file);
        perfilService.guardarTextoCv(usuarioId, textoExtraido);
        return new CvResponse(textoExtraido.length(), vistaPrevia(textoExtraido));
    }

    private String vistaPrevia(String textoExtraido) {
        return textoExtraido.length() <= VISTA_PREVIA_MAX_LENGTH ? textoExtraido : textoExtraido.substring(0, VISTA_PREVIA_MAX_LENGTH) + "...";
    }
}
