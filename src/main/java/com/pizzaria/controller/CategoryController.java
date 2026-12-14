package com.pizzaria.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.pizzaria.dto.request.CreateCategoryRequest;
import com.pizzaria.dto.response.CategoryResponse;
import com.pizzaria.security.AdminOnly;
import com.pizzaria.service.CategoryService;

import jakarta.validation.Valid;

// Rotas de categoria: criar (admin) e listar (logado)
@RestController
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping("/category")
    @AdminOnly
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse create(@Valid @RequestBody CreateCategoryRequest request) {
        return categoryService.create(request);
    }

    @GetMapping("/category")
    public List<CategoryResponse> list() {
        return categoryService.list();
    }
}
