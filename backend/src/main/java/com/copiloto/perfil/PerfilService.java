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
public class PerfilService {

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

    /**
     * Guarda el texto extraído del CV en el perfil del usuario.
     *
     * Está aquí, y no en CvService, por tres motivos:
     *
     * 1. Transacción: el cambio en la entidad solo se guarda (dirty checking) si se
     *    hace dentro de una transacción. Al llamarse desde otra clase (CvService),
     *    la llamada pasa por el proxy de Spring y el @Transactional se aplica.
     *    Si estuviera en CvService y se llamara desde otro método de la misma clase,
     *    la anotación se ignoraría y el texto no se guardaría.
     *
     * 2. Transacción corta: CvService lee el PDF (y más adelante llamará a la IA)
     *    fuera de cualquier transacción. Aquí solo se abre durante el instante del
     *    guardado, para no tener ocupada una conexión a la base de datos mientras
     *    se hacen operaciones lentas.
     *
     * 3. Encapsulación: el paquete perfil.cv no necesita acceder a la entidad Perfil.
     *    Así la entidad y el metodo buscar() no tienen que ser públicos, y solo este
     *    metodo queda expuesto al resto del módulo.
     */
    @Transactional
    public void guardarTextoCv(Long usuarioId, String textoExtraido) {
        buscar(usuarioId).guardarTextoCv(textoExtraido);
    }
}
