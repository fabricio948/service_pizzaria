package com.pizzaria.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.io.UncheckedIOException;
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

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

// Testes de POST /session: login certo devolve token; errado devolve 401
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "app.security.jwt.secret=test-secret-used-only-in-tests-0123456789")
class AuthControllerTest {

    private static final Path DATABASE_FILE = createTempDatabaseFile();

    private final HttpClient client = HttpClient.newHttpClient();

    @LocalServerPort
    private int port;

    @DynamicPropertySource
    static void databasePath(DynamicPropertyRegistry registry) {
        registry.add("app.database.path", () -> DATABASE_FILE.toString());
    }

    @Test
    void loginReturnsTokenAndUser() throws Exception {
        register("login@test.com");

        HttpResponse<String> response = post("/session", """
                {"email":"login@test.com","password":"123456"}
                """);

        assertEquals(200, response.statusCode());
        JsonObject body = JsonParser.parseString(response.body()).getAsJsonObject();
        assertEquals("login@test.com", body.get("email").getAsString());
        assertEquals("STAFF", body.get("role").getAsString());
        assertFalse(body.get("token").getAsString().isBlank());
    }

    @Test
    void wrongPasswordReturns401WithGenericMessage() throws Exception {
        register("senha@test.com");

        HttpResponse<String> response = post("/session", """
                {"email":"senha@test.com","password":"senha-errada"}
                """);

        assertEquals(401, response.statusCode());
        JsonObject body = JsonParser.parseString(response.body()).getAsJsonObject();
        assertEquals("E-mail ou senha inválidos", body.get("message").getAsString());
    }

    @Test
    void unknownEmailReturns401WithSameMessage() throws Exception {
        HttpResponse<String> wrongPassword = post("/session", """
                {"email":"naoexiste@test.com","password":"123456"}
                """);
        HttpResponse<String> unknownEmail = post("/session", """
                {"email":"outro@test.com","password":"123456"}
                """);

        assertEquals(401, wrongPassword.statusCode());
        assertEquals(401, unknownEmail.statusCode());
        assertEquals(
                JsonParser.parseString(wrongPassword.body()).getAsJsonObject().get("message").getAsString(),
                JsonParser.parseString(unknownEmail.body()).getAsJsonObject().get("message").getAsString());
    }

    private void register(String email) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/user"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("""
                        {"name":"Usuario Teste","email":"%s","password":"123456"}
                        """.formatted(email)))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(201, response.statusCode());
    }

    private HttpResponse<String> post(String path, String json) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private static Path createTempDatabaseFile() {
        try {
            return Files.createTempDirectory("pizzaria-test-").resolve("test.db");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
