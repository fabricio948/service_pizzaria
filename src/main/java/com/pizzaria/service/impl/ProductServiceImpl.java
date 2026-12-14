package com.pizzaria.service.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.pizzaria.dto.request.CreateProductRequest;
import com.pizzaria.dto.response.MessageResponse;
import com.pizzaria.dto.response.ProductResponse;
import com.pizzaria.exception.NotFoundException;
import com.pizzaria.mapper.ProductMapper;
import com.pizzaria.model.Product;
import com.pizzaria.repository.CategoryRepository;
import com.pizzaria.repository.ProductRepository;
import com.pizzaria.service.ProductService;
import com.pizzaria.storage.ImageStorage;

// Criação, listagem e soft delete de produtos
@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ImageStorage imageStorage;
    private final ProductMapper productMapper;

    public ProductServiceImpl(ProductRepository productRepository,
                              CategoryRepository categoryRepository,
                              ImageStorage imageStorage,
                              ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.imageStorage = imageStorage;
        this.productMapper = productMapper;
    }

    @Override
    public ProductResponse create(CreateProductRequest request, byte[] imageBytes, String imageName) {
        // A categoria precisa existir antes do produto (regra 7)
        categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new NotFoundException("Categoria não encontrada"));

        // Só a URL da imagem vai para o banco (regra 8)
        String banner = imageStorage.upload(imageBytes, imageName);

        Product product = new Product(
                UUID.randomUUID().toString(),
                request.name(),
                request.price(),
                request.description(),
                banner,
                false,
                request.categoryId()
        );
        productRepository.insert(product);
        return productMapper.toResponse(product);
    }

    @Override
    public List<ProductResponse> list(boolean disabled) {
        return productRepository.findByDisabled(disabled).stream()
                .map(productMapper::toResponse)
                .toList();
    }

    @Override
    public List<ProductResponse> listByCategory(String categoryId) {
        categoryRepository.findById(categoryId)
                .orElseThrow(() -> new NotFoundException("Categoria não encontrada"));
        return productRepository.findActiveByCategoryId(categoryId).stream()
                .map(productMapper::toResponse)
                .toList();
    }

    @Override
    public MessageResponse delete(String productId) {
        productRepository.findById(productId)
                .orElseThrow(() -> new NotFoundException("Produto não encontrado"));
        // Soft delete: marca disabled = true (regra 10)
        productRepository.disable(productId);
        return new MessageResponse("Produto desativado");
    }
}
