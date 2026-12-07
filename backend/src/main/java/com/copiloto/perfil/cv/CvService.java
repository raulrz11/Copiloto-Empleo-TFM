package com.copiloto.perfil.cv;

import com.copiloto.ia.ExtractorPerfil;
import com.copiloto.ia.PerfilExtraido;
import com.copiloto.perfil.PerfilService;
import com.copiloto.perfil.dto.PerfilPropuesto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class CvService {

    private static final int VISTA_PREVIA_MAX_LENGTH = 500; // Longitud máxima para la vista previa del CV

    private final ExtractorTextoPdf extractorTexto;
    private final PerfilService perfilService;
    private final ExtractorPerfil extractorPerfil;
    private final AnonimizadorCv anonimizador;


    CvService(ExtractorTextoPdf extractorTexto, PerfilService perfilService, ExtractorPerfil extractorPerfil, AnonimizadorCv anonimizador) {
        this.extractorTexto = extractorTexto;
        this.perfilService = perfilService;
        this.extractorPerfil = extractorPerfil;
        this.anonimizador = anonimizador;
    }

    /**
     * Extrae el texto del PDF y lo guarda en el perfil.
     *
     * Sin @Transactional a propósito: la lectura del PDF se hace fuera de la
     * transacción, y el guardado se delega en PerfilService.guardarTextoCv,
     * que abre su propia transacción solo durante el instante en que escribe.
     */
    CvResponse upload(Long usuarioId, byte[] file) {
        String textoExtraido = anonimizador.anonimizar(extractorTexto.extractTextFromPdf(file));
        perfilService.guardarTextoCv(usuarioId, textoExtraido);
        return new CvResponse(textoExtraido.length(), vistaPrevia(textoExtraido));
    }

    PerfilPropuesto generarPropuesta(Long usuarioId) {
        String texto = perfilService.textoCv(usuarioId);
        PerfilExtraido perfilExtraido = extractorPerfil.extraerPerfil(texto);
        return PropuestaMapper.convertir(perfilExtraido);
    }

    private String vistaPrevia(String textoExtraido) {
        return textoExtraido.length() <= VISTA_PREVIA_MAX_LENGTH ? textoExtraido : textoExtraido.substring(0, VISTA_PREVIA_MAX_LENGTH) + "...";
    }
}
