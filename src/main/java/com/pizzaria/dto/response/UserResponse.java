package com.pizzaria.dto.response;

import com.pizzaria.model.Role;

// Usuário devolvido pela API (nunca inclui a senha)
public record UserResponse(
        String id,
        String name,
        String email,
        Role role,
        String createdAt
) {
}
