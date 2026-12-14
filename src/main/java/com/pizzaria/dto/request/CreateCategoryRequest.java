package com.pizzaria.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Dados de entrada da criação de categoria
public record CreateCategoryRequest(
        @NotBlank(message = "nome é obrigatório")
        @Size(min = 3, message = "nome deve ter no mínimo 3 caracteres")
        String name
) {
}
