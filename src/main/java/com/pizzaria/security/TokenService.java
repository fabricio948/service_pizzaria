package com.pizzaria.security;

import com.pizzaria.model.User;

// Contrato para gerar e validar o token JWT
public interface TokenService {

    String generate(User user);

    String extractUserId(String token);
}
