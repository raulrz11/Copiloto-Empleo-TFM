package com.copiloto.comun;

import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // Es el metodo que Spring llama cuando falla un @Valid. Lo sobrescribimos para añadir el mapa errores
    /** Errores de validación de los DTOs (@Valid): 400 con el mensaje de cada campo. */
    @Override
    protected @Nullable ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        Map<String, String> errores = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> errores.putIfAbsent(error.getField(), error.getDefaultMessage()));
        ex.getBindingResult().getGlobalErrors()
                .forEach(error -> errores.putIfAbsent(error.getObjectName(), error.getDefaultMessage()));

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "Los datos enviados no son válidos");
        problema.setTitle("Datos no válidos");
        problema.setProperty("errores", errores);

        return handleExceptionInternal(ex, problema, headers, HttpStatus.BAD_REQUEST, request);
    }

    /** Validaciones de las entidades (fechas, campos vacíos...): 400. */
    @ExceptionHandler(IllegalArgumentException.class)
    ProblemDetail argumentoNoValido(IllegalArgumentException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problema.setTitle("Datos no válidos");
        return problema;
    }

    /** Restricciones de la base de datos (UNIQUE, claves foráneas...): 409. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail conflicto(DataIntegrityViolationException ex) {
        logger.warn("Violación de una restricción de la base de datos", ex);
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT, "La operación entra en conflicto con datos existentes");
        problema.setTitle("Conflicto");
        return problema;
    }

    /** Cualquier otro error: 500 con un mensaje genérico. */
    @ExceptionHandler(Exception.class)
    ProblemDetail errorInesperado(Exception ex) {
        logger.error("Error inesperado", ex);
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR, "Se ha producido un error inesperado");
        problema.setTitle("Error interno");
        return problema;
    }
}
