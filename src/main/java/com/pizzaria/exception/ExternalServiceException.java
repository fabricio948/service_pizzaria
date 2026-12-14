package com.pizzaria.exception;

// Falha ao falar com serviço externo (Cloudinary, Groq)
public class ExternalServiceException extends RuntimeException {

    public ExternalServiceException(String message) {
        super(message);
    }
}
