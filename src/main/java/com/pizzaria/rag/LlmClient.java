package com.pizzaria.rag;

// Contrato para falar com o serviço de LLM
public interface LlmClient {

    String answer(String prompt);
}
