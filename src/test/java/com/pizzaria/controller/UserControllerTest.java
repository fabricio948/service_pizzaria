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
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Date;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

// Testes de cadastro, login para obter token e rota protegida GET /me
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "app.security.jwt.secret=" + UserControllerTest.TEST_SECRET)
class UserControllerTest {

    static final String TEST_SECRET = "test-secret-used-only-in-tests-0123456789";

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
    void createsUserAndReturns201WithoutPassword() throws Exception {
        HttpResponse<String> response = post("/user", """
                {"name":"Fabricio","email":"fabricio@test.com","password":"123456"}
                """);

        assertEquals(201, response.statusCode());
        JsonObject body = JsonParser.parseString(response.body()).getAsJsonObject();
        assertEquals("Fabricio", body.get("name").getAsString());
        assertEquals("fabricio@test.com", body.get("email").getAsString());
        assertEquals("STAFF", body.get("role").getAsString());
        assertTrue(body.has("id"));
        assertTrue(body.has("createdAt"));
        assertFalse(body.has("password"));
    }

    @Test
    void duplicateEmailReturns409() throws Exception {
        register("repetido@test.com");

        HttpResponse<String> response = post("/user", """
                {"name":"Outro","email":"repetido@test.com","password":"123456"}
                """);

        assertEquals(409, response.statusCode());
        assertTrue(response.body().contains("E-mail já cadastrado"));
    }

    @Test
    void invalidInputReturns400WithFields() throws Exception {
        HttpResponse<String> response = post("/user", """
                {"name":"ab","email":"email-invalido","password":"123"}
                """);

        assertEquals(400, response.statusCode());
        JsonObject body = JsonParser.parseString(response.body()).getAsJsonObject();
        assertEquals("Dados inválidos", body.get("message").getAsString());
        assertTrue(body.getAsJsonArray("fields").size() >= 2);
    }

    @Test
    void malformedJsonReturns400WithStandardError() throws Exception {
        for (String body : java.util.List.of("{", "")) {
            HttpResponse<String> response = post("/user", body);

            assertEquals(400, response.statusCode());
            JsonObject error = JsonParser.parseString(response.body()).getAsJsonObject();
            assertEquals(400, error.get("status").getAsInt());
            assertEquals("Bad Request", error.get("error").getAsString());
            assertEquals("Dados inválidos", error.get("message").getAsString());
            assertTrue(error.has("timestamp"));
        }
    }

    @Test
    void passwordIsStoredAsBcryptHash() throws Exception {
        register("hash@test.com");

        String stored = jdbcClient.sql("SELECT password FROM users WHERE email = :email")
                .param("email", "hash@test.com")
                .query(String.class)
                .single();

        assertTrue(stored.startsWith("$2"));
        assertFalse(stored.contains("123456"));
    }

    @Test
    void meWithExpiredTokenReturns401() throws Exception {
        Instant now = Instant.now();
        String expired = Jwts.builder()
                .subject("qualquer")
                .issuedAt(Date.from(now.minusSeconds(7200)))
                .expiration(Date.from(now.minusSeconds(60)))
                .signWith(Keys.hmacShaKeyFor(TEST_SECRET.getBytes(StandardCharsets.UTF_8)),
                        Jwts.SIG.HS256)
                .compact();

        assertEquals(401, get("/me", expired).statusCode());
    }

    @Test
    void meReturnsLoggedUser() throws Exception {
        register("me@test.com");
        String token = login("me@test.com", "123456");

        HttpResponse<String> response = get("/me", token);

        assertEquals(200, response.statusCode());
        JsonObject body = JsonParser.parseString(response.body()).getAsJsonObject();
        assertEquals("me@test.com", body.get("email").getAsString());
        assertEquals("STAFF", body.get("role").getAsString());
        assertFalse(body.has("password"));
    }

    @Test
    void meWithoutTokenReturns401() throws Exception {
        HttpResponse<String> response = get("/me", null);
        assertEquals(401, response.statusCode());
    }

    @Test
    void meWithInvalidTokenReturns401() throws Exception {
        HttpResponse<String> response = get("/me", "token-invalido");
        assertEquals(401, response.statusCode());
    }

    @Test
    void meAcceptsCommonAuthorizationHeaderVariations() throws Exception {
        register("variacoes@test.com");
        String token = login("variacoes@test.com", "123456");

        for (String header : java.util.List.of(
                "Bearer Bearer " + token,
                "Bearer   " + token,
                "bearer " + token,
                "Bearer \"" + token + "\"",
                "Bearer '" + token + "'")) {
            HttpResponse<String> response = getWithAuthorization("/me", header);
            assertEquals(200, response.statusCode(), "header: " + header);
        }
    }

    private void register(String email) throws Exception {
        HttpResponse<String> response = post("/user", """
                {"name":"Usuario Teste","email":"%s","password":"123456"}
                """.formatted(email));
        assertEquals(201, response.statusCode());
    }

    private String login(String email, String password) throws Exception {
        HttpResponse<String> response = post("/session", """
                {"email":"%s","password":"%s"}
                """.formatted(email, password));
        assertEquals(200, response.statusCode());
        return JsonParser.parseString(response.body())
                .getAsJsonObject()
                .get("token")
                .getAsString();
    }

    private HttpResponse<String> post(String path, String json) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> get(String path, String token) throws Exception {
        return token == null
                ? getWithAuthorization(path, null)
                : getWithAuthorization(path, "Bearer " + token);
    }

    private HttpResponse<String> getWithAuthorization(String path, String authorization) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + path))
                .GET();
        if (authorization != null) {
            builder.header("Authorization", authorization);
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
