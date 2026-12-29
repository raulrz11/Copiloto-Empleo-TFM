package com.copiloto.perfil.dto;

import com.copiloto.perfil.TipoExperiencia;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.time.LocalDate;
import java.util.List;

public record ExperienciaRequest(
        @NotNull(message = "El tipo de experiencia es obligatorio")
        TipoExperiencia tipo,

        @NotBlank(message = "El título es obligatorio")
        @Size(max = 200, message = "El título no puede superar los {max} caracteres")
        String titulo,

        @Size(max = 200, message = "La organización no puede superar los {max} caracteres")
        String organizacion,

        @URL(regexp = "^https?://.*", message = "La URL debe ser válida")
        @Size(max = 500, message = "La URL no puede superar los {max} caracteres")
        String url,

        LocalDate fechaInicio,
        LocalDate fechaFin,

        @Size(max = 5000, message = "La descripción no puede superar los {max} caracteres")
        String descripcion,

        @Size(max = 30, message = "No puedes tener más de {max} habilidades")
        List<@NotBlank(message = "Las habilidades no pueden estar vacías")
        @Size(max = 100, message = "Cada habilidad no puede superar los {max} caracteres") String> habilidades
) {
    @AssertTrue(message = "La fecha de fin no puede ser anterior a la de inicio")
    // Si fechaInicio es null o fechaFin es null, se considera que las fechas son válidas. Si ambas fechas están presentes, se verifica que fechaFin no sea anterior a fechaInicio.
    // El metodo debe empezar por is para que la anotacion funcione como validador
    boolean isFechasValidas() {
        // Usamos isBefore con negacion porque queremos que fechaFin sea igual o posterior a fechaInicio
        return fechaInicio == null || fechaFin == null || !fechaFin.isBefore(fechaInicio);
    }
}
