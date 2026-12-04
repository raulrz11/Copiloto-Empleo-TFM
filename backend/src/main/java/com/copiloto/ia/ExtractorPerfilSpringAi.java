package com.copiloto.ia;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

@Component
class ExtractorPerfilSpringAi implements ExtractorPerfil {

    private final ChatClient chatClient;
    private final Resource promptSistema;

    ExtractorPerfilSpringAi(ChatClient.Builder builder, @Value("classpath:prompts/extraer-perfil-v2.st") Resource promptSistema) {
        this.chatClient = builder.build();
        this.promptSistema = promptSistema;
    }

    @Override
    public PerfilExtraido extraerPerfil(String textoCv) {
        return chatClient.prompt()
                // Pompt del sistema con las reglas de lo que debe hacer
                .system(promptSistema)
                // Prompt del usuario con el texto del CV
                .user(u -> u.text("Texto del CV:\n\n{cv}").param("cv", textoCv))
                .call()
                // Indica que queremos que la respuesta se mapee a la clase PerfilExtraido
                .entity(PerfilExtraido.class);
    }
}
