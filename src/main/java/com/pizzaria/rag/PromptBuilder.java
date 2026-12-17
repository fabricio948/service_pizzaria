package com.pizzaria.rag;

import java.util.List;

import org.springframework.stereotype.Component;

// Monta o prompt com regras fixas, contexto e pergunta
@Component
public class PromptBuilder {

    public String build(String question, List<String> snippets, String totals) {
        String context = snippets.isEmpty()
                ? "Nenhum trecho encontrado."
                : String.join("\n", snippets);
        return """
                Você é um assistente de uma pizzaria. Responda em português, curto e direto.
                Use somente o contexto abaixo. Se o contexto não tiver a resposta, diga que não encontrou, sem inventar.
                Valores em reais (R$ 29,90).

                Contexto:
                %s
                %s

                Pergunta:
                %s
                """.formatted(totals, context, question);
    }
}
