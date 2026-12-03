package com.copiloto.perfil.cv;

public class CvNotValidException extends IllegalArgumentException {

    public CvNotValidException(String message) {
        super(message);
    }
}
