package com.pizzaria.config;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.pizzaria.security.AuthInterceptor;

// Registra o interceptor de autenticação e libera o acesso do frontend (CORS)
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;
    private final List<String> allowedOrigins;

    public WebConfig(
            AuthInterceptor authInterceptor,
            @Value("${app.cors.allowed-origins:*}") String allowedOrigins) {
        this.authInterceptor = authInterceptor;
        // Lista separada por vírgula; "*" libera qualquer origem
        this.allowedOrigins = Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(origin -> !origin.isEmpty())
                .toList();
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Rotas públicas ficam de fora; todas as demais exigem token
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/user", "/session", "/health", "/error");
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // Sem cookies (a API usa Bearer token), então não precisa de credentials
        registry.addMapping("/**")
                .allowedOriginPatterns(allowedOrigins.toArray(String[]::new))
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("Authorization", "Content-Type")
                .maxAge(3600);
    }
}
