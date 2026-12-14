package com.pizzaria.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.pizzaria.dto.request.AddItemRequest;
import com.pizzaria.dto.request.CreateOrderRequest;
import com.pizzaria.dto.request.FinishOrderRequest;
import com.pizzaria.dto.request.SendOrderRequest;
import com.pizzaria.dto.response.ItemResponse;
import com.pizzaria.dto.response.MessageResponse;
import com.pizzaria.dto.response.OrderDetailResponse;
import com.pizzaria.dto.response.OrderResponse;
import com.pizzaria.service.OrderItemService;
import com.pizzaria.service.OrderService;

import jakarta.validation.Valid;

// Rotas de pedidos e itens (todas exigem login)
@RestController
public class OrderController {

    private final OrderService orderService;
    private final OrderItemService orderItemService;

    public OrderController(OrderService orderService, OrderItemService orderItemService) {
        this.orderService = orderService;
        this.orderItemService = orderItemService;
    }

    @PostMapping("/order")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse create(@Valid @RequestBody CreateOrderRequest request) {
        return orderService.create(request);
    }

    @GetMapping("/orders")
    public List<OrderResponse> list(
            @RequestParam(name = "draft", required = false) Boolean draft) {
        return orderService.list(draft);
    }

    @PostMapping("/order/add")
    @ResponseStatus(HttpStatus.CREATED)
    public ItemResponse addItem(@Valid @RequestBody AddItemRequest request) {
        return orderItemService.add(request);
    }

    @DeleteMapping("/order/remove")
    public MessageResponse removeItem(@RequestParam("item_id") String itemId) {
        return orderItemService.remove(itemId);
    }

    @GetMapping("/order/detail")
    public OrderDetailResponse detail(@RequestParam("order_id") String orderId) {
        return orderService.detail(orderId);
    }

    @PutMapping("/order/send")
    public OrderResponse send(@Valid @RequestBody SendOrderRequest request) {
        return orderService.send(request);
    }

    @PutMapping("/order/finish")
    public OrderResponse finish(@Valid @RequestBody FinishOrderRequest request) {
        return orderService.finish(request);
    }

    @DeleteMapping("/order")
    public MessageResponse delete(@RequestParam("order_id") String orderId) {
        return orderService.delete(orderId);
    }
}
