package com.pizzaria.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.pizzaria.dto.request.AskRequest;
import com.pizzaria.dto.response.AskResponse;
import com.pizzaria.service.AskService;

import jakarta.validation.Valid;

// Rota de pergunta em linguagem natural sobre cardápio e pedidos
@RestController
public class AskController {

    private final AskService askService;

    public AskController(AskService askService) {
        this.askService = askService;
    }

    @PostMapping("/ask")
    public AskResponse ask(@Valid @RequestBody AskRequest request) {
        return askService.ask(request);
    }
}
