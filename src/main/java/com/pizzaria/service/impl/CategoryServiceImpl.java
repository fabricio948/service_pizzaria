package com.pizzaria.service.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.pizzaria.dto.request.CreateCategoryRequest;
import com.pizzaria.dto.response.CategoryResponse;
import com.pizzaria.mapper.CategoryMapper;
import com.pizzaria.model.Category;
import com.pizzaria.repository.CategoryRepository;
import com.pizzaria.service.CategoryService;

// Criação e listagem de categorias
@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    public CategoryServiceImpl(CategoryRepository categoryRepository,
                               CategoryMapper categoryMapper) {
        this.categoryRepository = categoryRepository;
        this.categoryMapper = categoryMapper;
    }

    @Override
    public CategoryResponse create(CreateCategoryRequest request) {
        Category category = new Category(
                UUID.randomUUID().toString(),
                request.name()
        );
        categoryRepository.insert(category);
        return categoryMapper.toResponse(category);
    }

    @Override
    public List<CategoryResponse> list() {
        return categoryRepository.findAll().stream()
                .map(categoryMapper::toResponse)
                .toList();
    }
}
