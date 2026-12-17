package com.pizzaria.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.pizzaria.exception.ExternalServiceException;
import com.pizzaria.rag.LlmClient;

// Testes do POST /ask com um LLM falso (sem chamar a internet)
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "app.security.jwt.secret=test-secret-used-only-in-tests-0123456789")
class AskControllerTest {

    private static final Path DATABASE_FILE = createTempDatabaseFile();

    private final HttpClient client = HttpClient.newHttpClient();

    @Autowired
    private JdbcClient jdbcClient;

    @Autowired
    private FakeLlmClient fakeLlmClient;

    @LocalServerPort
    private int port;

    @DynamicPropertySource
    static void databasePath(DynamicPropertyRegistry registry) {
        registry.add("app.database.path", () -> DATABASE_FILE.toString());
    }

    @BeforeEach
    void resetFake() {
        fakeLlmClient.reset();
    }

    @Test
    void routeRequiresToken() throws Exception {
        HttpResponse<String> response = post("/ask", "{\"question\":\"Qual pizza tem calabresa?\"}", null);
        assertEquals(401, response.statusCode());
    }

    @Test
    void invalidQuestionReturns400() throws Exception {
        String token = staffToken("ask-validation@test.com");

        assertEquals(400, post("/ask", "{\"question\":\"\"}", token).statusCode());
        assertEquals(400, post("/ask", "{\"question\":\"" + "a".repeat(501) + "\"}", token).statusCode());
    }

    @Test
    void answersUsingIndexedProduct() throws Exception {
        String token = staffToken("ask-product@test.com");
        insertProduct("Pizza Calabresa", 2990, false);
        fakeLlmClient.response = "Tem Pizza Calabresa por R$ 29,90.";

        HttpResponse<String> response = post("/ask",
                "{\"question\":\"Qual pizza tem calabresa?\"}", token);

        assertEquals(200, response.statusCode());
        JsonObject body = JsonParser.parseString(response.body()).getAsJsonObject();
        assertEquals("Tem Pizza Calabresa por R$ 29,90.", body.get("answer").getAsString());
        assertTrue(fakeLlmClient.lastPrompt.contains("Produto: Pizza Calabresa"));
        assertTrue(fakeLlmClient.lastPrompt.contains("Preço: R$ 29,90"));
    }

    @Test
    void sendsExactTotalsCalculatedInSql() throws Exception {
        String token = staffToken("ask-totals@test.com");
        String product = insertProduct("Pizza Marguerita", 2990, false);
        insertOrder(product, 2, true);
        insertOrder(product, 1, false);

        HttpResponse<String> response = post("/ask",
                "{\"question\":\"Quanto vendi hoje?\"}", token);

        assertEquals(200, response.statusCode());
        assertTrue(fakeLlmClient.lastPrompt.contains(
                "Vendas de hoje (pedidos fechados): R$ 59,80 em 1 pedido(s)."));
        assertTrue(fakeLlmClient.lastPrompt.contains(
                "Pedidos abertos: 1 pedido(s), total atual R$ 29,90."));
    }

    @Test
    void saysNotFoundWhenNoSnippetMatches() throws Exception {
        String token = staffToken("ask-empty@test.com");
        fakeLlmClient.response = "Não encontrei essa informação no contexto.";

        HttpResponse<String> response = post("/ask",
                "{\"question\":\"Qual a previsão do tempo?\"}", token);

        assertEquals(200, response.statusCode());
        assertTrue(fakeLlmClient.lastPrompt.contains("Nenhum trecho encontrado."));
        assertTrue(response.body().contains("Não encontrei"));
    }

    @Test
    void promptNeverContainsEmailPasswordOrHash() throws Exception {
        String token = staffToken("ask-secret@test.com");

        assertEquals(200, post("/ask", "{\"question\":\"Quem são os usuários?\"}", token).statusCode());

        assertFalse(fakeLlmClient.lastPrompt.contains("ask-secret@test.com"));
        assertFalse(fakeLlmClient.lastPrompt.contains("123456"));
        assertFalse(fakeLlmClient.lastPrompt.contains("$2"));
    }

    @Test
    void unknownRouteReturns404() throws Exception {
        String token = staffToken("ask-unknown-route@test.com");

        HttpResponse<String> response = get("/nao-existe", token);

        assertEquals(404, response.statusCode());
        assertTrue(response.body().contains("Rota não encontrada"));
    }

    @Test
    void llmFailureReturns502() throws Exception {
        String token = staffToken("ask-fail@test.com");
        fakeLlmClient.failure = new ExternalServiceException(
                "Não foi possível obter resposta do serviço de IA");

        HttpResponse<String> response = post("/ask", "{\"question\":\"Tem pizza?\"}", token);

        assertEquals(502, response.statusCode());
        assertTrue(response.body().contains("Não foi possível obter resposta do serviço de IA"));
    }

    private String insertProduct(String name, int priceCents, boolean disabled) {
        String categoryId = UUID.randomUUID().toString();
        jdbcClient.sql("INSERT INTO categories (id, name) VALUES (:id, :name)")
                .param("id", categoryId)
                .param("name", "Pizzas")
                .update();
        String productId = UUID.randomUUID().toString();
        jdbcClient.sql("""
                INSERT INTO products (id, name, price_cents, description, banner, disabled, category_id)
                VALUES (:id, :name, :priceCents, :description, :banner, :disabled, :categoryId)
                """)
                .param("id", productId)
                .param("name", name)
                .param("priceCents", priceCents)
                .param("description", "Massa fina e queijo")
                .param("banner", "https://example.com/imagem.png")
                .param("disabled", disabled ? 1 : 0)
                .param("categoryId", categoryId)
                .update();
        return productId;
    }

    private void insertOrder(String productId, int amount, boolean finished) {
        String orderId = UUID.randomUUID().toString();
        jdbcClient.sql("""
                INSERT INTO orders (id, table_number, name, draft, status)
                VALUES (:id, 5, 'João', 0, :status)
                """)
                .param("id", orderId)
                .param("status", finished ? 1 : 0)
                .update();
        jdbcClient.sql("""
                INSERT INTO items (id, amount, order_id, product_id)
                VALUES (:id, :amount, :orderId, :productId)
                """)
                .param("id", UUID.randomUUID().toString())
                .param("amount", amount)
                .param("orderId", orderId)
                .param("productId", productId)
                .update();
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

    private HttpResponse<String> get(String path, String token) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .GET();
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }
        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> post(String path, String json, String token) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json));
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }
        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private static Path createTempDatabaseFile() {
        try {
            return Files.createTempFile("pizzaria-ask-test-", ".db");
        } catch (IOException exception) {
            throw new IllegalStateException("Não foi possível criar o banco temporário", exception);
        }
    }

    @TestConfiguration
    static class FakeLlmConfig {

        @Bean
        @Primary
        FakeLlmClient fakeLlmClient() {
            return new FakeLlmClient();
        }
    }

    static class FakeLlmClient implements LlmClient {

        String lastPrompt;
        String response = "Resposta do LLM falso.";
        RuntimeException failure;

        @Override
        public String answer(String prompt) {
            lastPrompt = prompt;
            if (failure != null) {
                throw failure;
            }
            return response;
        }

        void reset() {
            lastPrompt = null;
            response = "Resposta do LLM falso.";
            failure = null;
        }
    }
}
