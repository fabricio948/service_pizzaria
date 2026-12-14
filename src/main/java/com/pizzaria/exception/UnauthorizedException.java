package com.pizzaria.exception;

// Sem autenticação válida (login errado ou token ausente/inválido)
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }
}
