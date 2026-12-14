package com.pizzaria.model;

// Usuário do sistema
public class User {

    private final String id;
    private final String name;
    private final String email;
    private final String password;
    private final Role role;
    private final String createdAt;

    public User(String id, String name, String email, String password, Role role, String createdAt) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
        this.createdAt = createdAt;
    }

    // Usado antes de gravar no banco; createdAt vem do banco depois do insert
    public User(String id, String name, String email, String password, Role role) {
        this(id, name, email, password, role, null);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public Role getRole() {
        return role;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}
