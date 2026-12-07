package com.copiloto.perfil;

import com.copiloto.perfil.dto.*;
import com.copiloto.seguridad.UsuarioRegistradoEvent;
import org.springframework.context.event.EventListener;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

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

    private static <T> List<T> lista(List<T> valores) {
        return valores == null ? List.of() : valores;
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

    // Misma logica que guardarTextoCv: encapsulación y transacción corta
    @Transactional(readOnly = true)
    public String textoCv(Long usuarioId) {
        String texto = buscar(usuarioId).getCvTexto();

        if (texto == null || texto.isBlank()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No hay texto de CV, primero tienes que subir tu CV");
        }

        return texto;
    }

    /*------------------------Metodo para aplicar la prouesta del CV------------------------*/
    // Este metodo va en PerfilService y no en CvService porque es el perfil el que se encarga de guardar los datos, y asi no rompemos la encapsulacion.

    /**
     * Aplica al perfil una propuesta revisada por el usuario, todo en una transaccion:
     * si algo falla, no se guarda nada (nunca queda un perfil importado a medias).
     */
    @Transactional
    public PerfilResponse guardarPropuesta(Long usuarioId, PerfilPropuesto perfilPropuesto) {
        Perfil perfil = buscar(usuarioId);

        perfil.actualizarDatos(
                perfilPropuesto.titulo() != null ? perfilPropuesto.titulo() : perfil.getTitulo(),
                perfilPropuesto.resumen() != null ? perfilPropuesto.resumen() : perfil.getResumen()
        );

        // Para SUSTITUIR las experiencias en lugar de añadirlas, borra antes las actuales:
        // experienciaRepository.deleteAll(experienciaRepository.findByPerfilIdOrderByFechaInicioDesc(perfil.getId()));
        for (ExperienciaRequest experiencia : lista(perfilPropuesto.experiencias())){
            experienciaRepository.save(Experiencia.builder()
                    .perfil(perfil)
                    .tipo(experiencia.tipo())
                    .titulo(experiencia.titulo())
                    .organizacion(experiencia.organizacion())
                    .url(experiencia.url())
                    .fechaInicio(experiencia.fechaInicio())
                    .fechaFin(experiencia.fechaFin())
                    .descripcion(experiencia.descripcion())
                    .habilidades(experiencia.habilidades())
                    .build());
        }

        for (String nombre : lista(perfilPropuesto.habilidades())){
            String limpio = nombre.trim();
            if (!habilidadRepository.existsByPerfilIdAndNombreIgnoreCase(perfil.getId(), limpio)){
                habilidadRepository.save(new Habilidad(perfil, limpio));
            }
        }

        return toResponse(perfil);

    }
}
