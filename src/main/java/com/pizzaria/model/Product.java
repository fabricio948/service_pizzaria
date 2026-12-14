package com.pizzaria.model;

import java.math.BigDecimal;

// Produto do cardápio
public class Product {

    private final String id;
    private final String name;
    private final BigDecimal price;
    private final String description;
    private final String banner;
    private final boolean disabled;
    private final String categoryId;

    public Product(String id, String name, BigDecimal price, String description,
                   String banner, boolean disabled, String categoryId) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.description = description;
        this.banner = banner;
        this.disabled = disabled;
        this.categoryId = categoryId;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getDescription() {
        return description;
    }

    public String getBanner() {
        return banner;
    }

    public boolean isDisabled() {
        return disabled;
    }

    public String getCategoryId() {
        return categoryId;
    }
}
