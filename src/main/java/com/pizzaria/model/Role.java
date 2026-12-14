package com.pizzaria.model;

// Perfil do usuário; só ADMIN gerencia o cardápio
public enum Role {
    STAFF,
    ADMIN;

    public boolean canManageCatalog() {
        return this == ADMIN;
    }
}
