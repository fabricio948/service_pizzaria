package com.pizzaria.service.impl;

import org.springframework.stereotype.Service;

import com.pizzaria.dto.request.LoginRequest;
import com.pizzaria.dto.response.LoginResponse;
import com.pizzaria.exception.UnauthorizedException;
import com.pizzaria.mapper.UserMapper;
import com.pizzaria.model.User;
import com.pizzaria.repository.UserRepository;
import com.pizzaria.security.PasswordHasher;
import com.pizzaria.security.TokenService;
import com.pizzaria.service.AuthService;

// Confere e-mail e senha e devolve o token JWT
@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final TokenService tokenService;
    private final UserMapper userMapper;

    public AuthServiceImpl(UserRepository userRepository,
                           PasswordHasher passwordHasher,
                           TokenService tokenService,
                           UserMapper userMapper) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.tokenService = tokenService;
        this.userMapper = userMapper;
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email()).orElse(null);
        boolean passwordMatches = user != null
                && passwordHasher.matches(request.password(), user.getPassword());

        // E-mail ou senha errados devolvem a mesma mensagem (regra 5)
        if (!passwordMatches) {
            throw new UnauthorizedException("E-mail ou senha inválidos");
        }

        String token = tokenService.generate(user);
        return userMapper.toLoginResponse(user, token);
    }
}
