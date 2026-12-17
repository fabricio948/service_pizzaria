package com.pizzaria.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.pizzaria.rag.GroqLlmClient;
import com.pizzaria.rag.LlmClient;

// Cria o client do LLM com as variáveis do Groq no .env
@Configuration
public class LlmConfig {

    @Bean
    public LlmClient llmClient(
            @Value("${app.llm.groq.api-key:}") String apiKey,
            @Value("${app.llm.groq.base-url:https://api.groq.com/openai/v1}") String baseUrl,
            @Value("${app.llm.groq.model:}") String model) {
        return new GroqLlmClient(apiKey, baseUrl, model);
    }
}
