package com.pizzaria.mapper;

import org.springframework.stereotype.Component;

import com.pizzaria.dto.response.CategoryResponse;
import com.pizzaria.model.Category;

// Converte Category em DTO de resposta
@Component
public class CategoryMapper {

    public CategoryResponse toResponse(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName()
        );
    }
}
