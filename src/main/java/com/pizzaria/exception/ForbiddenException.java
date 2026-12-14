package com.pizzaria.exception;

// Autenticado, mas sem permissão (ex.: rota de ADMIN)
public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }
}
