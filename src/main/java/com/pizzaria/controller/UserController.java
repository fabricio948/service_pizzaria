package com.pizzaria.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.pizzaria.dto.request.CreateUserRequest;
import com.pizzaria.dto.response.UserResponse;
import com.pizzaria.security.AuthInterceptor;
import com.pizzaria.service.UserService;

import jakarta.validation.Valid;

// Rotas de usuário: cadastro (público) e dados do usuário logado
@RestController
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/user")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@Valid @RequestBody CreateUserRequest request) {
        return userService.create(request);
    }

    @GetMapping("/me")
    public UserResponse me(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) String userId) {
        return userService.findById(userId);
    }
}
