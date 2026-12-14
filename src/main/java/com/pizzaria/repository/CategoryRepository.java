package com.pizzaria.repository;

import java.util.List;

import com.pizzaria.model.Category;

// Contrato de acesso às categorias
public interface CategoryRepository {

    void insert(Category category);

    List<Category> findAll();
}
