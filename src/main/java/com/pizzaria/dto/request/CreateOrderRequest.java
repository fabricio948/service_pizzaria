package com.pizzaria.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

// Dados de entrada da criação de pedido (nome do cliente é opcional)
public record CreateOrderRequest(
        @NotNull(message = "mesa é obrigatória")
        @Positive(message = "mesa deve ser maior que zero")
        Integer table,

        String name
) {
}
