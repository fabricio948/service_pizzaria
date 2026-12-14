package com.pizzaria.controller;

import java.io.IOException;
import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.pizzaria.dto.request.CreateProductRequest;
import com.pizzaria.dto.response.MessageResponse;
import com.pizzaria.dto.response.ProductResponse;
import com.pizzaria.exception.ValidationException;
import com.pizzaria.security.AdminOnly;
import com.pizzaria.service.ProductService;

import jakarta.validation.Valid;

// Rotas de produto: criar, listar, desativar e listar por categoria
@RestController
public class ProductController {

    private static final Set<String> ALLOWED_IMAGE_TYPES =
            Set.of("image/jpeg", "image/png", "image/gif");
    private static final long MAX_IMAGE_BYTES = 5L * 1024 * 1024;

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping(value = "/product", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @AdminOnly
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse create(@Valid @ModelAttribute CreateProductRequest request,
                                  @RequestParam("file") MultipartFile file) {
        validateImage(file);
        String fileName = file.getOriginalFilename();
        if (fileName == null || fileName.isBlank()) {
            fileName = "image";
        }
        return productService.create(request, readBytes(file), fileName);
    }

    @GetMapping("/products")
    public List<ProductResponse> list(
            @RequestParam(name = "disabled", defaultValue = "false") boolean disabled) {
        return productService.list(disabled);
    }

    @DeleteMapping("/product")
    @AdminOnly
    public MessageResponse delete(@RequestParam("product_id") String productId) {
        return productService.delete(productId);
    }

    @GetMapping("/category/product")
    public List<ProductResponse> listByCategory(@RequestParam("category_id") String categoryId) {
        return productService.listByCategory(categoryId);
    }

    // Valida formato (jpeg, png, gif) e tamanho (máx. 5 MB) da imagem
    private void validateImage(MultipartFile file) {
        if (file.isEmpty()) {
            throw new ValidationException("Arquivo de imagem é obrigatório");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_IMAGE_TYPES.contains(contentType)) {
            throw new ValidationException("Formato de imagem inválido; use JPEG, PNG ou GIF");
        }
        if (file.getSize() > MAX_IMAGE_BYTES) {
            throw new ValidationException("Imagem deve ter no máximo 5 MB");
        }
    }

    private byte[] readBytes(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException exception) {
            throw new ValidationException("Não foi possível ler a imagem");
        }
    }
}
