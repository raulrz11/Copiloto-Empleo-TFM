package com.copiloto.perfil.cv;

import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

@Component
class AnonimizadorCv {

    private static final Pattern EMAIL = Pattern.compile("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}");

    // Usamos un pattern especifico para el formato español
    // Mas adelante podemos cambiarlos por uno mas generico si queremos soportar otros paises
    private static final Pattern TELEFONO = Pattern.compile("(?<!\\\\d)(?:\\\\+34\\\\s?)?(?:\\\\d[\\\\s.-]?){8}\\\\d(?!\\\\d)");

    String anonimizar (String texto) {
        if (texto == null || texto.isBlank()) {
            return texto;
        }

        texto = EMAIL.matcher(texto).replaceAll("[EMAIL]");
        texto = TELEFONO.matcher(texto).replaceAll("[TELEFONO]");

        return texto;
    }
}
