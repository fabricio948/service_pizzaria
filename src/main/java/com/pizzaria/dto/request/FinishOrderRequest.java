package com.pizzaria.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;

// Dados de entrada para finalizar um pedido
public record FinishOrderRequest(
        @JsonProperty("order_id")
        @NotBlank(message = "pedido é obrigatório")
        String orderId
) {
}
