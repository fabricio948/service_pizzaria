package com.pizzaria.service.impl;

import java.util.UUID;

import org.springframework.stereotype.Service;

import com.pizzaria.dto.request.CreateUserRequest;
import com.pizzaria.dto.response.UserResponse;
import com.pizzaria.exception.ConflictException;
import com.pizzaria.exception.NotFoundException;
import com.pizzaria.mapper.UserMapper;
import com.pizzaria.model.Role;
import com.pizzaria.model.User;
import com.pizzaria.repository.UserRepository;
import com.pizzaria.security.PasswordHasher;
import com.pizzaria.service.UserService;

// Cadastro (e-mail único, STAFF por padrão) e busca de usuário
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final UserMapper userMapper;

    public UserServiceImpl(UserRepository userRepository,
                           PasswordHasher passwordHasher,
                           UserMapper userMapper) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.userMapper = userMapper;
    }

    @Override
    public UserResponse create(CreateUserRequest request) {
        if (userRepository.findByEmail(request.email()).isPresent()) {
            throw new ConflictException("E-mail já cadastrado");
        }

        // Todo usuário novo nasce STAFF (regra 3)
        User user = new User(
                UUID.randomUUID().toString(),
                request.name(),
                request.email(),
                passwordHasher.hash(request.password()),
                Role.STAFF
        );
        userRepository.insert(user);

        // Relê do banco para trazer o created_at gerado pelo SQLite
        User saved = userRepository.findById(user.getId())
                .orElseThrow(() -> new IllegalStateException("Usuário não encontrado após cadastro"));
        return userMapper.toResponse(saved);
    }

    @Override
    public UserResponse findById(String id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Usuário não encontrado"));
        return userMapper.toResponse(user);
    }
}
