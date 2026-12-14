package com.pizzaria.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Dados de entrada do cadastro de usuário
public record CreateUserRequest(
        @NotBlank(message = "nome é obrigatório")
        @Size(min = 3, message = "nome deve ter no mínimo 3 caracteres")
        String name,

        @NotBlank(message = "e-mail é obrigatório")
        @Email(message = "e-mail inválido")
        String email,

        @NotBlank(message = "senha é obrigatória")
        @Size(min = 6, message = "senha deve ter no mínimo 6 caracteres")
        String password
) {
}
