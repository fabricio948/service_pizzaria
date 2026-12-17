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
    private static final String BEARER = "Bearer";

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

        String token = extractToken(request.getHeader(HttpHeaders.AUTHORIZATION));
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

    private String extractToken(String header) {
        if (header == null) {
            throw new UnauthorizedException("Token ausente");
        }

        String value = header.trim();
        if (!startsWithBearer(value)) {
            throw new UnauthorizedException("Token ausente");
        }

        // Tolera variações comuns de clientes: "Bearer" repetido e espaços extras
        while (startsWithBearer(value)) {
            value = value.substring(BEARER.length()).trim();
        }

        // Tolera aspas em volta do token (ex.: token salvo com JSON.stringify)
        if (value.length() >= 2 && ((value.startsWith("\"") && value.endsWith("\""))
                || (value.startsWith("'") && value.endsWith("'")))) {
            value = value.substring(1, value.length() - 1).trim();
        }
        return value;
    }

    private boolean startsWithBearer(String value) {
        return value.length() > BEARER.length()
                && value.regionMatches(true, 0, BEARER, 0, BEARER.length())
                && Character.isWhitespace(value.charAt(BEARER.length()));
    }

    private boolean requiresAdmin(Object handler) {
        if (handler instanceof HandlerMethod method) {
            return method.hasMethodAnnotation(AdminOnly.class)
                    || method.getBeanType().isAnnotationPresent(AdminOnly.class);
        }
        return false;
    }
}
