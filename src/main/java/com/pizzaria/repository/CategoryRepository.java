package com.pizzaria.repository;

import java.util.List;
import java.util.Optional;

import com.pizzaria.model.Category;

// Contrato de acesso às categorias
public interface CategoryRepository {

    void insert(Category category);

    Optional<Category> findById(String id);

    List<Category> findAll();
}
