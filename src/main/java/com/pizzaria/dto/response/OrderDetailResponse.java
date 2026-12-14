package com.pizzaria.dto.response;

import java.math.BigDecimal;
import java.util.List;

// Pedido com seus itens e o total calculado
public record OrderDetailResponse(
        String id,
        int table,
        String name,
        boolean draft,
        boolean status,
        String createdAt,
        BigDecimal total,
        List<ItemResponse> items
) {
}
