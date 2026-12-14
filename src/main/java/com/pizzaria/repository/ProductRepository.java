package com.pizzaria.repository;

import java.util.List;
import java.util.Optional;

import com.pizzaria.model.Product;

// Contrato de acesso aos produtos
public interface ProductRepository {

    void insert(Product product);

    Optional<Product> findById(String id);

    List<Product> findByDisabled(boolean disabled);

    List<Product> findActiveByCategoryId(String categoryId);

    void disable(String id);
}
