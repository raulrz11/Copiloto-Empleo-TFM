package com.copiloto.ia;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

@Component
class ExtractorPerfilSpringAi implements ExtractorPerfil {

    private final ChatClient chatClient;
    private final Resource promptSistema;
    private static final Logger log = LoggerFactory.getLogger(ExtractorPerfilSpringAi.class);

    ExtractorPerfilSpringAi(ChatClient.Builder builder, @Value("classpath:prompts/extraer-perfil-v2.st") Resource promptSistema) {
        this.chatClient = builder.build();
        this.promptSistema = promptSistema;
    }

    @Override
    public PerfilExtraido extraerPerfil(String textoCv) {
        PerfilExtraido resultado;

        try {
            resultado = chatClient.prompt()
                    // Pompt del sistema con las reglas de lo que debe hacer
                    .system(promptSistema)
                    // Prompt del usuario con el texto del CV
                    .user(u -> u.text("Texto del CV:\n\n{cv}").param("cv", textoCv))
                    .call()
                    // Indica que queremos que la respuesta se mapee a la clase PerfilExtraido
                    .entity(PerfilExtraido.class);

        // Fallo al comunicarse con Ollama: no conecta (ResourceAccessException), se agota el tiempo
        // o la respuesta llega cortada ("Error while extracting response") → 503
        }catch (RestClientException e){
            // ResourceAccessException es un tipo de RestClientException, así que queda cubierta
            // ResourceAccessException: la lanza el cliente HTTP de Spring cuando no consigue conectar (Ollama cerrado) o se agota el tiempo de espera. → 503.
            // ResourceAccessException es una RuntimeException, así que va primero.
            log.warn("No se ha podido contactar con la IA", e);
            throw new IaNoDisponibleException(e);
        }catch (RuntimeException e){
            log.warn("La IAha devuelto una respuesta que no se puede interpretar", e);
            throw new RespuestaIaNoValidaException(e);
        }

        // Aseguramos que no llegue null al mapper
        if (resultado == null) {
            log.warn("La IA ha devuelto una respuesta vacia");
            throw new RespuestaIaNoValidaException(null);
        }

        return resultado;
    }
}
