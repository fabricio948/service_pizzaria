package com.pizzaria.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Pergunta em linguagem natural para o POST /ask
public record AskRequest(
        @NotBlank(message = "pergunta é obrigatória")
        @Size(max = 500, message = "pergunta deve ter no máximo 500 caracteres")
        String question
) {
}
