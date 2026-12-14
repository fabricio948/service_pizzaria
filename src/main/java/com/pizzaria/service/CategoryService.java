package com.pizzaria.service;

import java.util.List;

import com.pizzaria.dto.request.CreateCategoryRequest;
import com.pizzaria.dto.response.CategoryResponse;

// Regras de negócio de categorias
public interface CategoryService {

    CategoryResponse create(CreateCategoryRequest request);

    List<CategoryResponse> list();
}
