package com.pizzaria.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;

// Dados de entrada para enviar o pedido (tira do rascunho e informa o cliente)
public record SendOrderRequest(
        @JsonProperty("order_id")
        @NotBlank(message = "pedido é obrigatório")
        String orderId,

        @NotBlank(message = "nome é obrigatório")
        String name
) {
}
