package com.pizzaria.service;

import com.pizzaria.dto.request.AddItemRequest;
import com.pizzaria.dto.response.ItemResponse;
import com.pizzaria.dto.response.MessageResponse;

// Regras de negócio dos itens de pedido
public interface OrderItemService {

    ItemResponse add(AddItemRequest request);

    MessageResponse remove(String itemId);
}
