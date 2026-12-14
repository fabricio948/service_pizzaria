package com.pizzaria.model;

// Item de um pedido: produto e quantidade
public class Item {

    private final String id;
    private final int amount;
    private final String orderId;
    private final String productId;

    public Item(String id, int amount, String orderId, String productId) {
        this.id = id;
        this.amount = amount;
        this.orderId = orderId;
        this.productId = productId;
    }

    public String getId() {
        return id;
    }

    public int getAmount() {
        return amount;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getProductId() {
        return productId;
    }
}
