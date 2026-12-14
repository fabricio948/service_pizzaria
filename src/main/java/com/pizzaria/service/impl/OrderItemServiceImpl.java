package com.pizzaria.service.impl;

import java.util.UUID;

import org.springframework.stereotype.Service;

import com.pizzaria.dto.request.AddItemRequest;
import com.pizzaria.dto.response.ItemResponse;
import com.pizzaria.dto.response.MessageResponse;
import com.pizzaria.exception.NotFoundException;
import com.pizzaria.exception.ValidationException;
import com.pizzaria.mapper.OrderMapper;
import com.pizzaria.model.Item;
import com.pizzaria.model.Product;
import com.pizzaria.repository.ItemRepository;
import com.pizzaria.repository.OrderRepository;
import com.pizzaria.repository.ProductRepository;
import com.pizzaria.service.OrderItemService;

// Adiciona e remove itens de um pedido
@Service
public class OrderItemServiceImpl implements OrderItemService {

    private final OrderRepository orderRepository;
    private final ItemRepository itemRepository;
    private final ProductRepository productRepository;
    private final OrderMapper orderMapper;

    public OrderItemServiceImpl(OrderRepository orderRepository,
                                ItemRepository itemRepository,
                                ProductRepository productRepository,
                                OrderMapper orderMapper) {
        this.orderRepository = orderRepository;
        this.itemRepository = itemRepository;
        this.productRepository = productRepository;
        this.orderMapper = orderMapper;
    }

    @Override
    public ItemResponse add(AddItemRequest request) {
        // Só adiciona se o pedido existe (regra 15)
        orderRepository.findById(request.orderId())
                .orElseThrow(() -> new NotFoundException("Pedido não encontrado"));

        // E se o produto existe e está ativo (regra 15)
        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new NotFoundException("Produto não encontrado"));
        if (product.isDisabled()) {
            throw new ValidationException("Produto desativado");
        }

        Item item = new Item(
                UUID.randomUUID().toString(),
                request.amount(),
                request.orderId(),
                request.productId()
        );
        itemRepository.insert(item);
        return orderMapper.toItemResponse(item, product);
    }

    @Override
    public MessageResponse remove(String itemId) {
        itemRepository.findById(itemId)
                .orElseThrow(() -> new NotFoundException("Item não encontrado"));
        itemRepository.deleteById(itemId);
        return new MessageResponse("Item removido");
    }
}
