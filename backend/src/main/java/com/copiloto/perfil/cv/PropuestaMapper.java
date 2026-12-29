package com.copiloto.perfil.cv;

import com.copiloto.ia.PerfilExtraido;
import com.copiloto.perfil.TipoExperiencia;
import com.copiloto.perfil.dto.ExperienciaRequest;
import com.copiloto.perfil.dto.PerfilPropuesto;

import java.time.LocalDate;
import java.time.Year;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

final class PropuestaMapper {

    private PropuestaMapper() {
    }

    static PerfilPropuesto convertir(PerfilExtraido perfilExtraido) {
        List<ExperienciaRequest> experiencias = perfilExtraido.experiencias() == null ? List.of() : perfilExtraido.experiencias().stream()
                .filter(Objects::nonNull)
                .filter(e -> texto(e.titulo(), 200) != null)
                .map(PropuestaMapper::experiencia)
                .limit(50)
                .toList();

        return new PerfilPropuesto(
                texto(perfilExtraido.titulo(), 150),
                texto(perfilExtraido.resumen(), 5000),
                experiencias,
                habilidades(perfilExtraido.habilidades(), 100)
        );
    }

    private static ExperienciaRequest experiencia(PerfilExtraido.ExperienciaExtraida experienciaExtraida) {
        LocalDate fechaInicio = fecha(experienciaExtraida.fechaInicio());
        LocalDate fechaFin = fecha(experienciaExtraida.fechaFin());
        if (fechaInicio != null && fechaFin != null && fechaFin.isBefore(fechaInicio)) {
            fechaFin = null; // Si la fecha de fin es anterior a la fecha de inicio, se ignora la fecha de fin
        }

        return new ExperienciaRequest(
                tipo(experienciaExtraida.tipo()),
                texto(experienciaExtraida.titulo(), 200),
                texto(experienciaExtraida.organizacion(), 100),
                null, // La IA no extrae la URL (ExperienciaExtraida no tiene ese campo); el usuario puede añadirla después
                fechaInicio,
                fechaFin,
                texto(experienciaExtraida.descripcion(), 5000),
                habilidades(experienciaExtraida.habilidades(), 30)
        );
    }

    // Valor del enum o, si la IA devuelve algo que no existe, OTRO (el usuario lo revisará)
    private static TipoExperiencia tipo(String valor) {
        if (valor == null){
            return TipoExperiencia.OTRO;
        }

        try {
            return TipoExperiencia.valueOf(valor.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return TipoExperiencia.OTRO;
        }
    }

    // Quita espacios, convierte los textos vacíos en null y recorta al máximo permitido
    private static String texto(String valor, int maxLength) {
        if (valor == null ||     valor.isBlank()) {
            return null;
        }

        String limpio = valor.trim();
        return limpio.length() > maxLength ? limpio.substring(0, maxLength) : limpio;
    }

    //Acepta AAAA-MM-DD, AAAA-MM o AAAA; cualquier otra cosa se deja vacía
    // Parsea las fechas que vienen del LLM ya que pueden venir en distintos formatos, y las convierte a LocalDate. Si no se puede parsear, devuelve null.
    private static LocalDate fecha(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        String v = valor.trim();
        try {
            return LocalDate.parse(v);
        } catch (DateTimeParseException ignored) { }
        try {
            return YearMonth.parse(v).atDay(1);
        } catch (DateTimeParseException ignored) { }
        try {
            return Year.parse(v).atDay(1);
        } catch (DateTimeParseException ignored) { }
        return null;
    }

    /** Sin vacíos, sin repetidos (sin distinguir mayúsculas) y como mucho "maximo" elementos. */
    private static List<String> habilidades(List<String> valores, int maximo) {
        Map<String, String> unicas = new LinkedHashMap<>();
        valores = valores == null ? List.of() : valores;

        for (String valor : valores) {
            String limpio = texto(valor, 100);
            if (limpio != null) {
                unicas.putIfAbsent(limpio.toLowerCase(), limpio);
            }
        }
        return unicas.values().stream().limit(maximo).toList();
    }


}
