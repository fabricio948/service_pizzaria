package com.pizzaria.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

// Testes de POST /category (admin) e GET /category (logado)
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "app.security.jwt.secret=test-secret-used-only-in-tests-0123456789")
class CategoryControllerTest {

    private static final Path DATABASE_FILE = createTempDatabaseFile();

    private final HttpClient client = HttpClient.newHttpClient();

    @Autowired
    private JdbcClient jdbcClient;

    @LocalServerPort
    private int port;

    @DynamicPropertySource
    static void databasePath(DynamicPropertyRegistry registry) {
        registry.add("app.database.path", () -> DATABASE_FILE.toString());
    }

    @Test
    void createWithoutTokenReturns401() throws Exception {
        HttpResponse<String> response = post("/category", """
                {"name":"Pizzas"}
                """, null);

        assertEquals(401, response.statusCode());
    }

    @Test
    void createAsStaffReturns403() throws Exception {
        register("staff-cat@test.com");
        String token = login("staff-cat@test.com", "123456");

        HttpResponse<String> response = post("/category", """
                {"name":"Pizzas"}
                """, token);

        assertEquals(403, response.statusCode());
    }

    @Test
    void createAsAdminReturns201() throws Exception {
        register("admin-cat@test.com");
        promoteToAdmin("admin-cat@test.com");
        String token = login("admin-cat@test.com", "123456");

        HttpResponse<String> response = post("/category", """
                {"name":"Bebidas"}
                """, token);

        assertEquals(201, response.statusCode());
        JsonObject body = JsonParser.parseString(response.body()).getAsJsonObject();
        assertEquals("Bebidas", body.get("name").getAsString());
        assertTrue(body.has("id"));
        assertFalse(body.get("id").getAsString().isBlank());
    }

    @Test
    void createWithInvalidNameReturns400() throws Exception {
        register("admin-invalid@test.com");
        promoteToAdmin("admin-invalid@test.com");
        String token = login("admin-invalid@test.com", "123456");

        HttpResponse<String> response = post("/category", """
                {"name":"ab"}
                """, token);

        assertEquals(400, response.statusCode());
    }

    @Test
    void listWithoutTokenReturns401() throws Exception {
        HttpResponse<String> response = get("/category", null);

        assertEquals(401, response.statusCode());
    }

    @Test
    void listReturnsCreatedCategories() throws Exception {
        register("admin-list@test.com");
        promoteToAdmin("admin-list@test.com");
        String token = login("admin-list@test.com", "123456");

        HttpResponse<String> created = post("/category", """
                {"name":"Sobremesas"}
                """, token);
        assertEquals(201, created.statusCode());

        HttpResponse<String> response = get("/category", token);

        assertEquals(200, response.statusCode());
        JsonArray body = JsonParser.parseString(response.body()).getAsJsonArray();
        boolean found = false;
        for (int i = 0; i < body.size(); i++) {
            JsonObject item = body.get(i).getAsJsonObject();
            if ("Sobremesas".equals(item.get("name").getAsString())) {
                found = true;
                assertTrue(item.has("id"));
            }
        }
        assertTrue(found);
    }

    private void register(String email) throws Exception {
        HttpResponse<String> response = post("/user", """
                {"name":"Usuario Teste","email":"%s","password":"123456"}
                """.formatted(email), null);
        assertEquals(201, response.statusCode());
    }

    private void promoteToAdmin(String email) {
        // Promove o usuário de teste a ADMIN direto no banco
        jdbcClient.sql("UPDATE users SET role = 'ADMIN' WHERE email = :email")
                .param("email", email)
                .update();
    }

    private String login(String email, String password) throws Exception {
        HttpResponse<String> response = post("/session", """
                {"email":"%s","password":"%s"}
                """.formatted(email, password), null);
        assertEquals(200, response.statusCode());
        return JsonParser.parseString(response.body())
                .getAsJsonObject()
                .get("token")
                .getAsString();
    }

    private HttpResponse<String> post(String path, String json, String token) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json));
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }
        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> get(String path, String token) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + path))
                .GET();
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }
        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private static Path createTempDatabaseFile() {
        try {
            return Files.createTempDirectory("pizzaria-test-").resolve("test.db");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
