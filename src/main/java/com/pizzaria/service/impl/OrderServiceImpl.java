package com.pizzaria.service.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.pizzaria.dto.request.CreateOrderRequest;
import com.pizzaria.dto.request.FinishOrderRequest;
import com.pizzaria.dto.request.SendOrderRequest;
import com.pizzaria.dto.response.MessageResponse;
import com.pizzaria.dto.response.OrderDetailResponse;
import com.pizzaria.dto.response.OrderResponse;
import com.pizzaria.exception.NotFoundException;
import com.pizzaria.mapper.OrderMapper;
import com.pizzaria.model.Item;
import com.pizzaria.model.Order;
import com.pizzaria.model.Product;
import com.pizzaria.repository.ItemRepository;
import com.pizzaria.repository.OrderRepository;
import com.pizzaria.repository.ProductRepository;
import com.pizzaria.service.OrderService;

// Criação, listagem, detalhe, envio, finalização e exclusão de pedidos
@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ItemRepository itemRepository;
    private final ProductRepository productRepository;
    private final OrderMapper orderMapper;

    public OrderServiceImpl(OrderRepository orderRepository,
                            ItemRepository itemRepository,
                            ProductRepository productRepository,
                            OrderMapper orderMapper) {
        this.orderRepository = orderRepository;
        this.itemRepository = itemRepository;
        this.productRepository = productRepository;
        this.orderMapper = orderMapper;
    }

    @Override
    public OrderResponse create(CreateOrderRequest request) {
        // Nasce rascunho e aberto; nome é opcional (regras 13 e 14)
        String name = request.name() == null ? "" : request.name();
        Order order = new Order(
                UUID.randomUUID().toString(),
                request.table(),
                name,
                true,
                false
        );
        orderRepository.insert(order);
        return orderMapper.toResponse(findSaved(order.getId()));
    }

    @Override
    public List<OrderResponse> list(Boolean draft) {
        List<Order> orders = draft == null
                ? orderRepository.findAll()
                : orderRepository.findByDraft(draft);
        return orders.stream()
                .map(orderMapper::toResponse)
                .toList();
    }

    @Override
    public OrderDetailResponse detail(String orderId) {
        Order order = findOrder(orderId);
        List<Item> items = itemRepository.findByOrderId(orderId);

        // Carrega cada produto uma única vez para montar itens e total
        Map<String, Product> productsById = new HashMap<>();
        for (Item item : items) {
            if (!productsById.containsKey(item.getProductId())) {
                Product product = productRepository.findById(item.getProductId())
                        .orElseThrow(() -> new NotFoundException("Produto não encontrado"));
                productsById.put(item.getProductId(), product);
            }
        }
        return orderMapper.toDetailResponse(order, items, productsById);
    }

    @Override
    public OrderResponse send(SendOrderRequest request) {
        findOrder(request.orderId());
        // Tira do rascunho e atualiza o nome do cliente (regra 16)
        orderRepository.updateSent(request.orderId(), request.name());
        return orderMapper.toResponse(findOrder(request.orderId()));
    }

    @Override
    public OrderResponse finish(FinishOrderRequest request) {
        findOrder(request.orderId());
        // Fecha o pedido (regra 17)
        orderRepository.finish(request.orderId());
        return orderMapper.toResponse(findOrder(request.orderId()));
    }

    @Override
    public MessageResponse delete(String orderId) {
        findOrder(orderId);
        // Remove o pedido e, em cascata, seus itens (regra 18)
        orderRepository.delete(orderId);
        return new MessageResponse("Pedido excluído");
    }

    private Order findOrder(String orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Pedido não encontrado"));
    }

    private Order findSaved(String orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalStateException("Pedido não encontrado após cadastro"));
    }
}
