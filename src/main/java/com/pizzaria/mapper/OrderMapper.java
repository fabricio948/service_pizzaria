package com.pizzaria.mapper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.pizzaria.dto.response.ItemResponse;
import com.pizzaria.dto.response.OrderDetailResponse;
import com.pizzaria.dto.response.OrderResponse;
import com.pizzaria.model.Item;
import com.pizzaria.model.Order;
import com.pizzaria.model.Product;

// Converte pedidos e itens em DTOs e calcula o total
@Component
public class OrderMapper {

    private final ProductMapper productMapper;

    public OrderMapper(ProductMapper productMapper) {
        this.productMapper = productMapper;
    }

    public OrderResponse toResponse(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getTableNumber(),
                order.getName(),
                order.isDraft(),
                order.isStatus(),
                order.getCreatedAt()
        );
    }

    public ItemResponse toItemResponse(Item item, Product product) {
        return new ItemResponse(
                item.getId(),
                item.getAmount(),
                productMapper.toResponse(product)
        );
    }

    public OrderDetailResponse toDetailResponse(Order order, List<Item> items,
                                                Map<String, Product> productsById) {
        List<ItemResponse> itemResponses = items.stream()
                .map(item -> toItemResponse(item, productsById.get(item.getProductId())))
                .toList();

        // Total do pedido = soma de quantidade x preço de cada item
        BigDecimal total = items.stream()
                .map(item -> productsById.get(item.getProductId()).getPrice()
                        .multiply(BigDecimal.valueOf(item.getAmount())))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        return new OrderDetailResponse(
                order.getId(),
                order.getTableNumber(),
                order.getName(),
                order.isDraft(),
                order.isStatus(),
                order.getCreatedAt(),
                total,
                itemResponses
        );
    }
}
