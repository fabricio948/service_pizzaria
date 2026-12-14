package com.pizzaria.controller;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.pizzaria.exception.ExternalServiceException;
import com.pizzaria.storage.ImageStorage;

// Testes de produtos: criação com upload (falso), listagem, soft delete e categoria
@Import(ProductControllerTest.FakeStorageConfig.class)
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "app.security.jwt.secret=test-secret-used-only-in-tests-0123456789")
class ProductControllerTest {

    private static final Path DATABASE_FILE = createTempDatabaseFile();

    private final HttpClient client = HttpClient.newHttpClient();

    @Autowired
    private JdbcClient jdbcClient;

    @Autowired
    private FakeImageStorage fakeImageStorage;

    @LocalServerPort
    private int port;

    @DynamicPropertySource
    static void databasePath(DynamicPropertyRegistry registry) {
        registry.add("app.database.path", () -> DATABASE_FILE.toString());
    }

    @BeforeEach
    void resetFakeStorage() {
        fakeImageStorage.fail = false;
        fakeImageStorage.lastBytes = null;
        fakeImageStorage.lastFileName = null;
    }

    @Test
    void createWithoutTokenReturns401() throws Exception {
        HttpResponse<String> response = postMultipart("/product", null,
                productFields("Pizza", "29.90", "Descrição", "qualquer"),
                "pizza.png", new byte[]{1, 2, 3}, "image/png");

        assertEquals(401, response.statusCode());
    }

    @Test
    void createAsStaffReturns403() throws Exception {
        register("staff-product@test.com");
        String token = login("staff-product@test.com", "123456");
        String adminToken = adminToken("admin-staff-product@test.com");
        String categoryId = createCategory(adminToken);

        HttpResponse<String> response = postMultipart("/product", token,
                productFields("Pizza", "29.90", "Descrição", categoryId),
                "pizza.png", new byte[]{1, 2, 3}, "image/png");

        assertEquals(403, response.statusCode());
    }

    @Test
    void createAsAdminReturns201AndStoresPriceInCents() throws Exception {
        String token = adminToken("admin-create-product@test.com");
        String categoryId = createCategory(token);
        byte[] image = new byte[]{10, 20, 30};

        HttpResponse<String> response = postMultipart("/product", token,
                productFields("Pizza Calabresa", "29.90", "Muito boa", categoryId),
                "pizza.png", image, "image/png");

        assertEquals(201, response.statusCode());
        JsonObject body = JsonParser.parseString(response.body()).getAsJsonObject();
        assertEquals("Pizza Calabresa", body.get("name").getAsString());
        assertEquals(0, new BigDecimal("29.90").compareTo(body.get("price").getAsBigDecimal()));
        assertEquals("Muito boa", body.get("description").getAsString());
        assertEquals("https://res.cloudinary.com/fake/products/pizza.png",
                body.get("banner").getAsString());
        assertFalse(body.get("disabled").getAsBoolean());
        assertEquals(categoryId, body.get("categoryId").getAsString());
        assertArrayEquals(image, fakeImageStorage.lastBytes);
        assertEquals("pizza.png", fakeImageStorage.lastFileName);

        String productId = body.get("id").getAsString();
        Integer priceCents = jdbcClient.sql("SELECT price_cents FROM products WHERE id = :id")
                .param("id", productId)
                .query(Integer.class)
                .single();
        assertEquals(2990, priceCents);
    }

    @Test
    void createWithUnknownCategoryReturns404() throws Exception {
        String token = adminToken("admin-unknown-cat@test.com");

        HttpResponse<String> response = postMultipart("/product", token,
                productFields("Pizza", "29.90", "Descrição", "categoria-nao-existe"),
                "pizza.png", new byte[]{1}, "image/png");

        assertEquals(404, response.statusCode());
        assertTrue(response.body().contains("Categoria não encontrada"));
    }

    @Test
    void createWithInvalidFileTypeReturns400() throws Exception {
        String token = adminToken("admin-invalid-file@test.com");
        String categoryId = createCategory(token);

        HttpResponse<String> response = postMultipart("/product", token,
                productFields("Pizza", "29.90", "Descrição", categoryId),
                "pizza.txt", new byte[]{1}, "text/plain");

        assertEquals(400, response.statusCode());
    }

    @Test
    void createWithInvalidFieldsReturns400() throws Exception {
        String token = adminToken("admin-invalid-fields@test.com");
        String categoryId = createCategory(token);

        HttpResponse<String> response = postMultipart("/product", token,
                productFields("", "-1.00", "", categoryId),
                "pizza.png", new byte[]{1}, "image/png");

        assertEquals(400, response.statusCode());
        JsonObject body = JsonParser.parseString(response.body()).getAsJsonObject();
        assertEquals("Dados inválidos", body.get("message").getAsString());
        assertTrue(body.getAsJsonArray("fields").size() >= 2);
    }

    @Test
    void createWithInvalidPriceFormatReturns400() throws Exception {
        String token = adminToken("admin-invalid-price@test.com");
        String categoryId = createCategory(token);

        HttpResponse<String> response = postMultipart("/product", token,
                productFields("Pizza", "abc", "Descrição", categoryId),
                "pizza.png", new byte[]{1}, "image/png");

        assertEquals(400, response.statusCode());
        assertTrue(response.body().contains("valor inválido"));
    }

    @Test
    void createWhenImageStorageFailsReturns502() throws Exception {
        String token = adminToken("admin-storage-fail@test.com");
        String categoryId = createCategory(token);
        fakeImageStorage.fail = true;

        HttpResponse<String> response = postMultipart("/product", token,
                productFields("Pizza", "29.90", "Descrição", categoryId),
                "pizza.png", new byte[]{1}, "image/png");

        assertEquals(502, response.statusCode());
    }

    @Test
    void softDeleteHidesProductFromDefaultLists() throws Exception {
        String token = adminToken("admin-delete-product@test.com");
        String categoryId = createCategory(token);
        String productA = createProduct(token, categoryId, "Pizza A");
        String productB = createProduct(token, categoryId, "Pizza B");

        HttpResponse<String> deleteResponse = delete("/product?product_id=" + productA, token);
        assertEquals(200, deleteResponse.statusCode());

        JsonArray active = getJsonArray("/products", token);
        assertFalse(containsId(active, productA));
        assertTrue(containsId(active, productB));

        JsonArray disabled = getJsonArray("/products?disabled=true", token);
        assertTrue(containsId(disabled, productA));
        assertFalse(containsId(disabled, productB));

        JsonArray byCategory = getJsonArray("/category/product?category_id=" + categoryId, token);
        assertFalse(containsId(byCategory, productA));
        assertTrue(containsId(byCategory, productB));
    }

    @Test
    void deleteAsStaffReturns403() throws Exception {
        String adminToken = adminToken("admin-staff-delete@test.com");
        String categoryId = createCategory(adminToken);
        String productId = createProduct(adminToken, categoryId, "Pizza A");
        register("staff-delete-product@test.com");
        String staffToken = login("staff-delete-product@test.com", "123456");

        HttpResponse<String> response = delete("/product?product_id=" + productId, staffToken);

        assertEquals(403, response.statusCode());
        assertTrue(containsId(getJsonArray("/products", adminToken), productId));
    }

    @Test
    void deleteUnknownProductReturns404() throws Exception {
        String token = adminToken("admin-delete-unknown@test.com");

        HttpResponse<String> response = delete("/product?product_id=nao-existe", token);

        assertEquals(404, response.statusCode());
    }

    @Test
    void listByUnknownCategoryReturns404() throws Exception {
        register("staff-unknown-cat@test.com");
        String token = login("staff-unknown-cat@test.com", "123456");

        HttpResponse<String> response = get("/category/product?category_id=nao-existe", token);

        assertEquals(404, response.statusCode());
    }

    @Test
    void protectedRoutesRequireToken() throws Exception {
        assertEquals(401, get("/products", null).statusCode());
        assertEquals(401, delete("/product?product_id=x", null).statusCode());
        assertEquals(401, get("/category/product?category_id=x", null).statusCode());
    }

    private Map<String, String> productFields(String name, String price, String description,
                                              String categoryId) {
        return Map.of(
                "name", name,
                "price", price,
                "description", description,
                "category_id", categoryId
        );
    }

    private String createProduct(String token, String categoryId, String name) throws Exception {
        HttpResponse<String> response = postMultipart("/product", token,
                productFields(name, "29.90", "Descrição", categoryId),
                "pizza.png", new byte[]{1}, "image/png");
        assertEquals(201, response.statusCode());
        return JsonParser.parseString(response.body()).getAsJsonObject().get("id").getAsString();
    }

    private String createCategory(String token) throws Exception {
        HttpResponse<String> response = post("/category", """
                {"name":"Pizzas"}
                """, token);
        assertEquals(201, response.statusCode());
        return JsonParser.parseString(response.body()).getAsJsonObject().get("id").getAsString();
    }

    private String adminToken(String email) throws Exception {
        register(email);
        jdbcClient.sql("UPDATE users SET role = 'ADMIN' WHERE email = :email")
                .param("email", email)
                .update();
        return login(email, "123456");
    }

    private void register(String email) throws Exception {
        HttpResponse<String> response = post("/user", """
                {"name":"Usuario Teste","email":"%s","password":"123456"}
                """.formatted(email), null);
        assertEquals(201, response.statusCode());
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

    private JsonArray getJsonArray(String path, String token) throws Exception {
        HttpResponse<String> response = get(path, token);
        assertEquals(200, response.statusCode());
        return JsonParser.parseString(response.body()).getAsJsonArray();
    }

    private boolean containsId(JsonArray array, String id) {
        for (int i = 0; i < array.size(); i++) {
            if (id.equals(array.get(i).getAsJsonObject().get("id").getAsString())) {
                return true;
            }
        }
        return false;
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

    private HttpResponse<String> postMultipart(String path, String token,
                                               Map<String, String> fields,
                                               String fileName, byte[] fileBytes,
                                               String contentType) throws Exception {
        String boundary = "----pizzaria" + System.nanoTime();
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        for (Map.Entry<String, String> field : fields.entrySet()) {
            write(body, "--" + boundary + "\r\n"
                    + "Content-Disposition: form-data; name=\"" + field.getKey() + "\"\r\n\r\n"
                    + field.getValue() + "\r\n");
        }
        write(body, "--" + boundary + "\r\n"
                + "Content-Disposition: form-data; name=\"file\"; filename=\"" + fileName + "\"\r\n"
                + "Content-Type: " + contentType + "\r\n\r\n");
        body.write(fileBytes);
        write(body, "\r\n--" + boundary + "--\r\n");

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .POST(HttpRequest.BodyPublishers.ofByteArray(body.toByteArray()));
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }
        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private void write(ByteArrayOutputStream output, String text) {
        output.writeBytes(text.getBytes(StandardCharsets.UTF_8));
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

    private HttpResponse<String> delete(String path, String token) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + path))
                .DELETE();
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

    @TestConfiguration
    static class FakeStorageConfig {

        @Bean
        @Primary
        FakeImageStorage fakeImageStorage() {
            return new FakeImageStorage();
        }
    }

    // Armazenamento falso: devolve URL local e nunca chama a internet
    static class FakeImageStorage implements ImageStorage {

        boolean fail;
        byte[] lastBytes;
        String lastFileName;

        @Override
        public String upload(byte[] bytes, String fileName) {
            if (fail) {
                throw new ExternalServiceException("Falha ao enviar imagem para o Cloudinary");
            }
            lastBytes = bytes;
            lastFileName = fileName;
            return "https://res.cloudinary.com/fake/products/" + fileName;
        }
    }
}
