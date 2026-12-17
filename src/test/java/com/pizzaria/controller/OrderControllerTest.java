package com.pizzaria.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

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

// Testes dos 8 endpoints de pedidos e itens
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "app.security.jwt.secret=test-secret-used-only-in-tests-0123456789")
class OrderControllerTest {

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
    void allRoutesRequireToken() throws Exception {
        assertEquals(401, post("/order", "{\"table\":1}", null).statusCode());
        assertEquals(401, get("/orders", null).statusCode());
        assertEquals(401, post("/order/add", "{\"order_id\":\"x\",\"product_id\":\"y\",\"amount\":1}", null).statusCode());
        assertEquals(401, delete("/order/remove?item_id=x", null).statusCode());
        assertEquals(401, get("/order/detail?order_id=x", null).statusCode());
        assertEquals(401, put("/order/send", "{\"order_id\":\"x\",\"name\":\"A\"}", null).statusCode());
        assertEquals(401, put("/order/finish", "{\"order_id\":\"x\"}", null).statusCode());
        assertEquals(401, delete("/order?order_id=x", null).statusCode());
    }

    @Test
    void createOrderStartsAsDraftWithEmptyName() throws Exception {
        String token = staffToken("order-create@test.com");

        HttpResponse<String> response = post("/order", """
                {"table":5}
                """, token);

        assertEquals(201, response.statusCode());
        JsonObject body = JsonParser.parseString(response.body()).getAsJsonObject();
        assertEquals(5, body.get("table").getAsInt());
        assertEquals("", body.get("name").getAsString());
        assertTrue(body.get("draft").getAsBoolean());
        assertFalse(body.get("status").getAsBoolean());
        assertFalse(body.get("id").getAsString().isBlank());
        assertTrue(body.has("createdAt"));
    }

    @Test
    void createOrderWithInvalidTableReturns400() throws Exception {
        String token = staffToken("order-invalid@test.com");

        HttpResponse<String> zero = post("/order", """
                {"table":0,"name":"João"}
                """, token);
        HttpResponse<String> missing = post("/order", """
                {"name":"João"}
                """, token);

        assertEquals(400, zero.statusCode());
        assertEquals(400, missing.statusCode());
    }

    @Test
    void createOrderWithWrongFieldTypeReturns400() throws Exception {
        String token = staffToken("order-wrong-type@test.com");

        HttpResponse<String> response = post("/order", """
                {"table":"abc"}
                """, token);

        assertEquals(400, response.statusCode());
        JsonObject body = JsonParser.parseString(response.body()).getAsJsonObject();
        assertEquals("Dados inválidos", body.get("message").getAsString());
    }

    @Test
    void listOrdersFiltersByDraft() throws Exception {
        String token = staffToken("order-list@test.com");
        String draftOrder = createOrder(token, 1, "Rascunho");
        String sentOrder = createOrder(token, 2, "Enviado");
        assertEquals(200, put("/order/send", """
                {"order_id":"%s","name":"Cliente"}
                """.formatted(sentOrder), token).statusCode());

        JsonArray all = getJsonArray("/orders", token);
        assertTrue(containsId(all, draftOrder));
        assertTrue(containsId(all, sentOrder));

        JsonArray drafts = getJsonArray("/orders?draft=true", token);
        assertTrue(containsId(drafts, draftOrder));
        assertFalse(containsId(drafts, sentOrder));

        JsonArray sent = getJsonArray("/orders?draft=false", token);
        assertFalse(containsId(sent, draftOrder));
        assertTrue(containsId(sent, sentOrder));
    }

    @Test
    void addItemsAndDetailComputesTotal() throws Exception {
        String token = staffToken("order-items@test.com");
        String orderId = createOrder(token, 3, null);
        String pizza = insertProduct("Pizza Calabresa", 2990, false);
        String drink = insertProduct("Refrigerante", 1050, false);

        HttpResponse<String> first = post("/order/add", """
                {"order_id":"%s","product_id":"%s","amount":2}
                """.formatted(orderId, pizza), token);
        assertEquals(201, first.statusCode());
        JsonObject item = JsonParser.parseString(first.body()).getAsJsonObject();
        assertEquals(2, item.get("amount").getAsInt());
        assertEquals("Pizza Calabresa", item.get("product").getAsJsonObject().get("name").getAsString());

        assertEquals(201, post("/order/add", """
                {"order_id":"%s","product_id":"%s","amount":1}
                """.formatted(orderId, drink), token).statusCode());

        HttpResponse<String> detailResponse = get("/order/detail?order_id=" + orderId, token);
        assertEquals(200, detailResponse.statusCode());
        JsonObject detail = JsonParser.parseString(detailResponse.body()).getAsJsonObject();
        assertEquals(orderId, detail.get("id").getAsString());
        assertEquals(3, detail.get("table").getAsInt());
        assertTrue(new BigDecimal("70.30").compareTo(detail.get("total").getAsBigDecimal()) == 0);
        assertEquals(2, detail.get("items").getAsJsonArray().size());
    }

    @Test
    void detailOfUnknownOrderReturns404() throws Exception {
        String token = staffToken("order-detail-404@test.com");

        assertEquals(404, get("/order/detail?order_id=nao-existe", token).statusCode());
    }

    @Test
    void addItemValidationsReturn404Or400() throws Exception {
        String token = staffToken("order-add-valid@test.com");
        String orderId = createOrder(token, 4, null);
        String activeProduct = insertProduct("Ativa", 1000, false);
        String disabledProduct = insertProduct("Desativada", 1000, true);

        assertEquals(404, post("/order/add", """
                {"order_id":"nao-existe","product_id":"%s","amount":1}
                """.formatted(activeProduct), token).statusCode());
        assertEquals(404, post("/order/add", """
                {"order_id":"%s","product_id":"nao-existe","amount":1}
                """.formatted(orderId), token).statusCode());

        HttpResponse<String> disabled = post("/order/add", """
                {"order_id":"%s","product_id":"%s","amount":1}
                """.formatted(orderId, disabledProduct), token);
        assertEquals(400, disabled.statusCode());
        assertTrue(disabled.body().contains("Produto desativado"));

        assertEquals(400, post("/order/add", """
                {"order_id":"%s","product_id":"%s","amount":0}
                """.formatted(orderId, activeProduct), token).statusCode());
        assertEquals(400, post("/order/add", """
                {"order_id":"%s","amount":1}
                """.formatted(orderId), token).statusCode());
    }

    @Test
    void removeItemRemovesOnlyThatItem() throws Exception {
        String token = staffToken("order-remove@test.com");
        String orderId = createOrder(token, 6, null);
        String product = insertProduct("Pizza", 2500, false);
        String itemId = addItem(token, orderId, product, 1);
        addItem(token, orderId, product, 2);

        HttpResponse<String> response = delete("/order/remove?item_id=" + itemId, token);
        assertEquals(200, response.statusCode());

        JsonObject detail = JsonParser.parseString(
                get("/order/detail?order_id=" + orderId, token).body()).getAsJsonObject();
        assertEquals(1, detail.get("items").getAsJsonArray().size());
        assertEquals(404, delete("/order/remove?item_id=" + itemId, token).statusCode());
    }

    @Test
    void sendOrderUpdatesNameAndDraft() throws Exception {
        String token = staffToken("order-send@test.com");
        String orderId = createOrder(token, 7, null);

        HttpResponse<String> response = put("/order/send", """
                {"order_id":"%s","name":"Maria"}
                """.formatted(orderId), token);

        assertEquals(200, response.statusCode());
        JsonObject body = JsonParser.parseString(response.body()).getAsJsonObject();
        assertEquals("Maria", body.get("name").getAsString());
        assertFalse(body.get("draft").getAsBoolean());

        assertEquals(400, put("/order/send", """
                {"order_id":"%s","name":""}
                """.formatted(orderId), token).statusCode());
        assertEquals(404, put("/order/send", """
                {"order_id":"nao-existe","name":"Maria"}
                """, token).statusCode());
    }

    @Test
    void finishOrderClosesIt() throws Exception {
        String token = staffToken("order-finish@test.com");
        String orderId = createOrder(token, 8, "Cliente");

        HttpResponse<String> response = put("/order/finish", """
                {"order_id":"%s"}
                """.formatted(orderId), token);

        assertEquals(200, response.statusCode());
        JsonObject body = JsonParser.parseString(response.body()).getAsJsonObject();
        assertTrue(body.get("status").getAsBoolean());
        assertEquals(404, put("/order/finish", """
                {"order_id":"nao-existe"}
                """, token).statusCode());
    }

    @Test
    void deleteOrderRemovesOrderAndItems() throws Exception {
        String token = staffToken("order-delete@test.com");
        String orderId = createOrder(token, 9, "Cliente");
        String product = insertProduct("Pizza", 2000, false);
        addItem(token, orderId, product, 1);

        HttpResponse<String> response = delete("/order?order_id=" + orderId, token);
        assertEquals(200, response.statusCode());
        assertEquals(404, get("/order/detail?order_id=" + orderId, token).statusCode());
        Integer remainingItems = jdbcClient.sql("SELECT COUNT(*) FROM items WHERE order_id = :id")
                .param("id", orderId)
                .query(Integer.class)
                .single();
        assertEquals(0, remainingItems);

        assertEquals(404, delete("/order?order_id=nao-existe", token).statusCode());
    }

    private String createOrder(String token, int table, String name) throws Exception {
        String json = name == null
                ? "{\"table\":" + table + "}"
                : "{\"table\":" + table + ",\"name\":\"" + name + "\"}";
        HttpResponse<String> response = post("/order", json, token);
        assertEquals(201, response.statusCode());
        return JsonParser.parseString(response.body()).getAsJsonObject().get("id").getAsString();
    }

    private String addItem(String token, String orderId, String productId, int amount) throws Exception {
        HttpResponse<String> response = post("/order/add", """
                {"order_id":"%s","product_id":"%s","amount":%d}
                """.formatted(orderId, productId, amount), token);
        assertEquals(201, response.statusCode());
        return JsonParser.parseString(response.body()).getAsJsonObject().get("id").getAsString();
    }

    private String insertProduct(String name, int priceCents, boolean disabled) {
        // Fixture direta no banco para não depender de upload de imagem nos testes
        String categoryId = UUID.randomUUID().toString();
        jdbcClient.sql("INSERT INTO categories (id, name) VALUES (:id, :name)")
                .param("id", categoryId)
                .param("name", "Categoria " + categoryId)
                .update();
        String productId = UUID.randomUUID().toString();
        jdbcClient.sql("""
                INSERT INTO products (id, name, price_cents, description, banner, disabled, category_id)
                VALUES (:id, :name, :priceCents, :description, :banner, :disabled, :categoryId)
                """)
                .param("id", productId)
                .param("name", name)
                .param("priceCents", priceCents)
                .param("description", "Descrição")
                .param("banner", "https://example.com/imagem.png")
                .param("disabled", disabled ? 1 : 0)
                .param("categoryId", categoryId)
                .update();
        return productId;
    }

    private String staffToken(String email) throws Exception {
        HttpResponse<String> register = post("/user", """
                {"name":"Usuario Teste","email":"%s","password":"123456"}
                """.formatted(email), null);
        assertEquals(201, register.statusCode());
        HttpResponse<String> login = post("/session", """
                {"email":"%s","password":"123456"}
                """.formatted(email), null);
        assertEquals(200, login.statusCode());
        return JsonParser.parseString(login.body()).getAsJsonObject().get("token").getAsString();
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
        return send(request(path, token)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json)));
    }

    private HttpResponse<String> put(String path, String json, String token) throws Exception {
        return send(request(path, token)
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json)));
    }

    private HttpResponse<String> get(String path, String token) throws Exception {
        return send(request(path, token).GET());
    }

    private HttpResponse<String> delete(String path, String token) throws Exception {
        return send(request(path, token).DELETE());
    }

    private HttpRequest.Builder request(String path, String token) {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + path));
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }
        return builder;
    }

    private HttpResponse<String> send(HttpRequest.Builder builder) throws Exception {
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
