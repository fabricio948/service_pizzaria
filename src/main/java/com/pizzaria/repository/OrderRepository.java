package com.pizzaria.repository;

import java.util.List;
import java.util.Optional;

import com.pizzaria.model.Order;

// Contrato de acesso aos pedidos
public interface OrderRepository {

    void insert(Order order);

    Optional<Order> findById(String id);

    List<Order> findAll();

    List<Order> findByDraft(boolean draft);

    void updateSent(String id, String name);

    void finish(String id);

    void delete(String id);
}
