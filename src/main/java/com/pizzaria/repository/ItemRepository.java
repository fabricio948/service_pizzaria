package com.pizzaria.repository;

import java.util.List;
import java.util.Optional;

import com.pizzaria.model.Item;

// Contrato de acesso aos itens de pedido
public interface ItemRepository {

    void insert(Item item);

    Optional<Item> findById(String id);

    List<Item> findByOrderId(String orderId);

    void deleteById(String id);
}
