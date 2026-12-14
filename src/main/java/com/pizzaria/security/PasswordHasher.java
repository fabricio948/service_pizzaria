package com.pizzaria.security;

// Contrato para gerar e comparar hash de senha
public interface PasswordHasher {

    String hash(String rawPassword);

    boolean matches(String rawPassword, String hashedPassword);
}
