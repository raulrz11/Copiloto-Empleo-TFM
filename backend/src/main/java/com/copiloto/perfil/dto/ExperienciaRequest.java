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
        @NotNull TipoExperiencia tipo,
        @NotBlank @Size(max = 200) String titulo,
        @Size(max = 200) String organizacion,
        @URL @Size(max = 500) String url,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        @Size(max = 5000) String descripcion,
        @Size(max = 30) List<@NotBlank @Size(max = 100) String> habilidades
) {
    @AssertTrue(message = "La fecha de fin no puede ser anterior a la de inicio")
    // Si fechaInicio es null o fechaFin es null, se considera que las fechas son válidas. Si ambas fechas están presentes, se verifica que fechaFin no sea anterior a fechaInicio.
    // El metodo debe empezar por is para que la anotacion funcione como validador
    boolean isFechasValidas() {
        // Usamos isBefore con negacion porque queremos que fechaFin sea igual o posterior a fechaInicio
        return fechaInicio == null || fechaFin == null || !fechaFin.isBefore(fechaInicio);
    }
}
