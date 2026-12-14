package com.pizzaria.service;

import java.util.List;

import com.pizzaria.dto.request.CreateProductRequest;
import com.pizzaria.dto.response.MessageResponse;
import com.pizzaria.dto.response.ProductResponse;

// Regras de negócio de produtos
public interface ProductService {

    ProductResponse create(CreateProductRequest request, byte[] imageBytes, String imageName);

    List<ProductResponse> list(boolean disabled);

    List<ProductResponse> listByCategory(String categoryId);

    MessageResponse delete(String productId);
}
