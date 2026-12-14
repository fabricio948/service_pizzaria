package com.pizzaria.exception;

// Recurso repetido (ex.: e-mail já cadastrado)
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
