package com.pizzaria.dto.response;

import com.pizzaria.model.Role;

// Resposta do login com o token JWT
public record LoginResponse(
        String id,
        String name,
        String email,
        Role role,
        String token
) {
}
