package com.pizzaria.dto.response;

// Pedido devolvido pela API (sem itens)
public record OrderResponse(
        String id,
        int table,
        String name,
        boolean draft,
        boolean status,
        String createdAt
) {
}
