package com.pizzaria.dto.response;

import java.math.BigDecimal;

// Produto devolvido pela API
public record ProductResponse(
        String id,
        String name,
        BigDecimal price,
        String description,
        String banner,
        boolean disabled,
        String categoryId
) {
}
