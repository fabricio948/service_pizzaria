package com.pizzaria.security;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import com.pizzaria.exception.ForbiddenException;
import com.pizzaria.exception.UnauthorizedException;
import com.pizzaria.model.User;
import com.pizzaria.repository.UserRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// Lê o token das rotas protegidas e checa @AdminOnly
@Component
public class AuthInterceptor implements HandlerInterceptor {

    public static final String USER_ID_ATTRIBUTE = "userId";
    private static final String BEARER_PREFIX = "Bearer ";

    private final TokenService tokenService;
    private final UserRepository userRepository;

    public AuthInterceptor(TokenService tokenService, UserRepository userRepository) {
        this.tokenService = tokenService;
        this.userRepository = userRepository;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // Preflight do CORS (OPTIONS) não leva token; a requisição real continua protegida
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }

        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith(BEARER_PREFIX)) {
            throw new UnauthorizedException("Token ausente");
        }

        String token = header.substring(BEARER_PREFIX.length());
        String userId = tokenService.extractUserId(token);
        request.setAttribute(USER_ID_ATTRIBUTE, userId);

        // Primeiro autentica (acima), depois autoriza (abaixo)
        if (requiresAdmin(handler)) {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new UnauthorizedException("Usuário do token não encontrado"));
            if (!user.getRole().canManageCatalog()) {
                throw new ForbiddenException("Acesso restrito a administradores");
            }
        }
        return true;
    }

    private boolean requiresAdmin(Object handler) {
        if (handler instanceof HandlerMethod method) {
            return method.hasMethodAnnotation(AdminOnly.class)
                    || method.getBeanType().isAnnotationPresent(AdminOnly.class);
        }
        return false;
    }
}
