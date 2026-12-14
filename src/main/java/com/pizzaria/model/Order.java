package com.pizzaria.model;

// Pedido de uma mesa; draft = rascunho, status = fechado
public class Order {

    private final String id;
    private final int tableNumber;
    private final String name;
    private final boolean draft;
    private final boolean status;
    private final String createdAt;

    public Order(String id, int tableNumber, String name, boolean draft, boolean status,
                 String createdAt) {
        this.id = id;
        this.tableNumber = tableNumber;
        this.name = name;
        this.draft = draft;
        this.status = status;
        this.createdAt = createdAt;
    }

    // Usado antes de gravar no banco; createdAt vem do banco depois do insert
    public Order(String id, int tableNumber, String name, boolean draft, boolean status) {
        this(id, tableNumber, name, draft, status, null);
    }

    public String getId() {
        return id;
    }

    public int getTableNumber() {
        return tableNumber;
    }

    public String getName() {
        return name;
    }

    public boolean isDraft() {
        return draft;
    }

    public boolean isStatus() {
        return status;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}
