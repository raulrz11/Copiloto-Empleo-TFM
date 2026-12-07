package com.copiloto.ia;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

public class RespuestaIaNoValidaException extends ErrorResponseException {

    public RespuestaIaNoValidaException(Throwable cause) {
        super(HttpStatus.BAD_GATEWAY, problema(), cause);
    }

    private static ProblemDetail problema() {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY,
                "La Ia no ha devuelto una respuesta válida, intentalo mas tarde");
        problema.setTitle("Respuesta de IA no válida");
        return problema;
    }
}
