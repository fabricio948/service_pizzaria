package com.pizzaria.rag;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.pizzaria.exception.ExternalServiceException;

// Chama a API do Groq (formato OpenAI) via HTTP
public class GroqLlmClient implements LlmClient {

    private static final Duration TIMEOUT = Duration.ofSeconds(30);

    private final String apiKey;
    private final String baseUrl;
    private final String model;
    private final HttpClient httpClient;

    public GroqLlmClient(String apiKey, String baseUrl, String model) {
        this.apiKey = apiKey;
        this.baseUrl = baseUrl;
        this.model = model;
        this.httpClient = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();
    }

    @Override
    public String answer(String prompt) {
        if (isBlank(apiKey) || isBlank(baseUrl) || isBlank(model)) {
            throw new ExternalServiceException("Serviço de IA não configurado");
        }

        JsonObject message = new JsonObject();
        message.addProperty("role", "user");
        message.addProperty("content", prompt);
        JsonArray messages = new JsonArray();
        messages.add(message);
        JsonObject payload = new JsonObject();
        payload.addProperty("model", model);
        payload.add("messages", messages);

        HttpRequest request = HttpRequest.newBuilder(URI.create(endpoint()))
                .timeout(TIMEOUT)
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
                .build();

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new ExternalServiceException("Não foi possível obter resposta do serviço de IA");
            }
            return extractAnswer(response.body());
        } catch (IOException exception) {
            throw new ExternalServiceException("Não foi possível obter resposta do serviço de IA");
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new ExternalServiceException("Não foi possível obter resposta do serviço de IA");
        }
    }

    private String endpoint() {
        String base = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        return base + "/chat/completions";
    }

    private String extractAnswer(String responseBody) {
        try {
            JsonObject root = JsonParser.parseString(responseBody).getAsJsonObject();
            String content = root.getAsJsonArray("choices")
                    .get(0)
                    .getAsJsonObject()
                    .getAsJsonObject("message")
                    .get("content")
                    .getAsString();
            if (isBlank(content)) {
                throw new ExternalServiceException("Resposta vazia do serviço de IA");
            }
            return content.trim();
        } catch (RuntimeException exception) {
            if (exception instanceof ExternalServiceException external) {
                throw external;
            }
            throw new ExternalServiceException("Resposta inválida do serviço de IA");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
