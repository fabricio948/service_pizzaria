package com.pizzaria.service;

import java.util.List;

import com.pizzaria.dto.request.CreateOrderRequest;
import com.pizzaria.dto.request.FinishOrderRequest;
import com.pizzaria.dto.request.SendOrderRequest;
import com.pizzaria.dto.response.MessageResponse;
import com.pizzaria.dto.response.OrderDetailResponse;
import com.pizzaria.dto.response.OrderResponse;

// Regras de negócio dos pedidos
public interface OrderService {

    OrderResponse create(CreateOrderRequest request);

    List<OrderResponse> list(Boolean draft);

    OrderDetailResponse detail(String orderId);

    OrderResponse send(SendOrderRequest request);

    OrderResponse finish(FinishOrderRequest request);

    MessageResponse delete(String orderId);
}
