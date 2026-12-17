package com.pizzaria.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

// Testes do CORS: preflight passa sem token e a rota real continua protegida
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "app.security.jwt.secret=test-secret-used-only-in-tests-0123456789")
class CorsConfigTest {

    private static final Path DATABASE_FILE = createTempDatabaseFile();
    private static final String FRONT_ORIGIN = "http://localhost:5173";

    private final HttpClient client = HttpClient.newHttpClient();

    @LocalServerPort
    private int port;

    @DynamicPropertySource
    static void databasePath(DynamicPropertyRegistry registry) {
        registry.add("app.database.path", () -> DATABASE_FILE.toString());
    }

    @Test
    void preflightIsAllowedWithoutToken() throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/me"))
                .method("OPTIONS", HttpRequest.BodyPublishers.noBody())
                .header("Origin", FRONT_ORIGIN)
                .header("Access-Control-Request-Method", "GET")
                .header("Access-Control-Request-Headers", "Authorization")
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(200, response.statusCode());
        assertNotNull(response.headers().firstValue("Access-Control-Allow-Origin").orElse(null));
        assertTrue(response.headers().firstValue("Access-Control-Allow-Methods").orElse("").contains("GET"));
        assertTrue(response.headers().firstValue("Access-Control-Allow-Headers").orElse("")
                .toLowerCase().contains("authorization"));
    }

    @Test
    void protectedRouteStillRequiresTokenAndSendsCorsHeader() throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/me"))
                .GET()
                .header("Origin", FRONT_ORIGIN)
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(401, response.statusCode());
        assertNotNull(response.headers().firstValue("Access-Control-Allow-Origin").orElse(null));
    }

    private static Path createTempDatabaseFile() {
        try {
            return Files.createTempFile("pizzaria-cors-test-", ".db");
        } catch (IOException exception) {
            throw new IllegalStateException("Não foi possível criar o banco temporário", exception);
        }
    }
}
