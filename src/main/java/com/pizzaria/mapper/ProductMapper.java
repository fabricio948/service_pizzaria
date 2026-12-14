package com.pizzaria.mapper;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.stereotype.Component;

import com.pizzaria.dto.response.ProductResponse;
import com.pizzaria.model.Product;

// Converte Product em DTO e faz a troca BigDecimal <-> centavos
@Component
public class ProductMapper {

    public ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getPrice().setScale(2, RoundingMode.HALF_UP),
                product.getDescription(),
                product.getBanner(),
                product.isDisabled(),
                product.getCategoryId()
        );
    }

    public int toPriceCents(BigDecimal price) {
        // Arredonda para 2 casas e transforma em centavos inteiros
        return price.setScale(2, RoundingMode.HALF_UP).movePointRight(2).intValueExact();
    }

    public BigDecimal toPrice(int priceCents) {
        // Transforma centavos inteiros em reais com 2 casas
        return BigDecimal.valueOf(priceCents)
                .movePointLeft(2)
                .setScale(2, RoundingMode.HALF_UP);
    }
}
