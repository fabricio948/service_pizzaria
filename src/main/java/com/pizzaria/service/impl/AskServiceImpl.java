package com.pizzaria.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.pizzaria.dto.request.AskRequest;
import com.pizzaria.dto.response.AskResponse;
import com.pizzaria.rag.KnowledgeIndexer;
import com.pizzaria.rag.LlmClient;
import com.pizzaria.rag.PromptBuilder;
import com.pizzaria.rag.Retriever;
import com.pizzaria.service.AskService;

// Orquestra índice, busca, prompt e chamada ao LLM
@Service
public class AskServiceImpl implements AskService {

    private final KnowledgeIndexer knowledgeIndexer;
    private final Retriever retriever;
    private final PromptBuilder promptBuilder;
    private final LlmClient llmClient;

    public AskServiceImpl(KnowledgeIndexer knowledgeIndexer,
                          Retriever retriever,
                          PromptBuilder promptBuilder,
                          LlmClient llmClient) {
        this.knowledgeIndexer = knowledgeIndexer;
        this.retriever = retriever;
        this.promptBuilder = promptBuilder;
        this.llmClient = llmClient;
    }

    @Override
    public AskResponse ask(AskRequest request) {
        knowledgeIndexer.reindex();
        List<String> snippets = retriever.search(request.question());
        String prompt = promptBuilder.build(request.question(), snippets, retriever.exactTotals());
        return new AskResponse(llmClient.answer(prompt));
    }
}
