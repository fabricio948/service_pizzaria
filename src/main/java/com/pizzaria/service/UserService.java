package com.pizzaria.service;

import com.pizzaria.dto.request.CreateUserRequest;
import com.pizzaria.dto.response.UserResponse;

// Regras de negócio de usuários
public interface UserService {

    UserResponse create(CreateUserRequest request);

    UserResponse findById(String id);
}
