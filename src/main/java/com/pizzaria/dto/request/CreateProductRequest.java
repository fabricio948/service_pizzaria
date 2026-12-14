package com.pizzaria.dto.request;

import java.math.BigDecimal;

import org.springframework.web.bind.annotation.BindParam;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// Dados de entrada da criação de produto (multipart/form-data)
public record CreateProductRequest(
        @NotBlank(message = "nome é obrigatório")
        String name,

        @NotNull(message = "preço é obrigatório")
        @DecimalMin(value = "0.0", inclusive = true, message = "preço deve ser maior ou igual a zero")
        BigDecimal price,

        @NotBlank(message = "descrição é obrigatória")
        String description,

        @NotBlank(message = "categoria é obrigatória")
        @BindParam("category_id")
        String categoryId
) {
}
