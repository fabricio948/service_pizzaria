package com.pizzaria.dto.response;

// Item de pedido devolvido pela API
public record ItemResponse(
        String id,
        int amount,
        ProductResponse product
) {
}
