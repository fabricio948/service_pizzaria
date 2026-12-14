package com.pizzaria.exception;

// Dado inválido em regra de validação (ex.: imagem com formato errado)
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }
}
