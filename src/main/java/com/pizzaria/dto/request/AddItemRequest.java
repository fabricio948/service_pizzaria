package com.pizzaria.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

// Dados de entrada para adicionar um item ao pedido
public record AddItemRequest(
        @JsonProperty("order_id")
        @NotBlank(message = "pedido é obrigatório")
        String orderId,

        @JsonProperty("product_id")
        @NotBlank(message = "produto é obrigatório")
        String productId,

        @NotNull(message = "quantidade é obrigatória")
        @Positive(message = "quantidade deve ser maior que zero")
        Integer amount
) {
}
