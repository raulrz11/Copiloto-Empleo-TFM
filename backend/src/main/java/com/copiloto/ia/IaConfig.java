package com.copiloto.ia;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.restclient.RestClientCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;

import java.time.Duration;

@Configuration
class IaConfig {

    /**
     * Fija los tiempos de espera de las llamadas HTTP a la IA.
     *
     * Spring AI usa internamente un RestClient (el cliente HTTP de Spring) para hablar con
     * Ollama. Un RestClientCustomizer es un bean que Spring Boot aplica a cada RestClient
     * que crea, y permite ajustarlo antes de usarlo. Aquí lo usamos para que una llamada a
     * la IA nunca se quede esperando indefinidamente.
     *
     * Afecta a todos los RestClient de la aplicación (ahora solo existe el de la IA).
     */
    @Bean
    RestClientCustomizer tiemposDeEsperaIa(
            @Value("${app.ia.timeout-conexion:5s}") Duration timeoutConexion,
            @Value("${app.ia.timeout-respuesta:120s}") Duration timeoutRespuesta) {

        // Devolvemos una función que Spring Boot ejecutará sobre el "constructor" (builder) de cada RestClient antes de crearlo.
        return builder -> {
            // La "fábrica de peticiones" es la pieza que realmente abre las conexiones HTTP.
            // SimpleClientHttpRequestFactory usa el cliente HTTP que trae Java de serie.
            SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
            factory.setConnectTimeout(timeoutConexion);
            factory.setReadTimeout(timeoutRespuesta);
            builder.requestFactory(factory);
        };
    }

}
