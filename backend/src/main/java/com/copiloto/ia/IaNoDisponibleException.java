package com.copiloto.ia;

import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

public class IaNoDisponibleException extends ErrorResponseException {

    public IaNoDisponibleException(Throwable cause) {
        super(HttpStatus.SERVICE_UNAVAILABLE, problema(), cause);
    }

    private static ProblemDetail problema() {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE,
                "El servicio de IA no está disponible, intentalo mas tarde");
        problema.setTitle("IA no disponible");
        return problema;
    }
}
