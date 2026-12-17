package com.pizzaria.service;

import com.pizzaria.dto.request.AskRequest;
import com.pizzaria.dto.response.AskResponse;

// Contrato da consulta em linguagem natural
public interface AskService {

    AskResponse ask(AskRequest request);
}
