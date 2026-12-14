package com.pizzaria.repository;

import java.util.Optional;

import com.pizzaria.model.User;

// Contrato de acesso aos usuários
public interface UserRepository {

    void insert(User user);

    Optional<User> findById(String id);

    Optional<User> findByEmail(String email);
}
