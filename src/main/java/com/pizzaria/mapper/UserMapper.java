package com.pizzaria.mapper;

import org.springframework.stereotype.Component;

import com.pizzaria.dto.response.LoginResponse;
import com.pizzaria.dto.response.UserResponse;
import com.pizzaria.model.User;

// Converte User em DTOs de resposta
@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt()
        );
    }

    public LoginResponse toLoginResponse(User user, String token) {
        return new LoginResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                token
        );
    }
}
