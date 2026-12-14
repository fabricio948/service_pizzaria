package com.pizzaria.service;

import com.pizzaria.dto.request.LoginRequest;
import com.pizzaria.dto.response.LoginResponse;

// Regras de negócio de autenticação
public interface AuthService {

    LoginResponse login(LoginRequest request);
}
