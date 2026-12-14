package com.pizzaria.exception;

// Recurso não encontrado no banco
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
