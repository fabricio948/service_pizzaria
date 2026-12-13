# Projeto — LLM e RAG

Objetivo: perguntar em linguagem natural sobre cardápio e pedidos. Exemplos: "Qual pizza tem calabresa?", "Quanto vendi hoje?", "Quais pedidos da mesa 5 estão abertos?".

## RAG em uma frase

Primeiro **buscar** no banco os trechos relevantes, depois **mandar** só esses trechos ao LLM junto com a pergunta, para ele responder com base em dados reais.

## Provedor

**Groq**: empresa própria de inferência (não é da OpenAI), mas a API segue o formato da OpenAI (`/chat/completions`). Variáveis:

```env
GROQ_API_KEY=
GROQ_MODEL=
GROQ_BASE_URL=https://api.groq.com/openai/v1
```

O nome do modelo é confirmado na Etapa 8 na documentação atual do Groq (modelos mudam).

## Fluxo de `POST /ask`

```
pergunta
  -> Retriever: busca no SQLite FTS5 os N trechos mais parecidos
  -> PromptBuilder: monta o prompt (regras + trechos + pergunta)
  -> LlmClient: chama o Groq
  -> resposta em texto
```

## Peças (pacote `rag`)

| Peça | Função |
|---|---|
| `KnowledgeIndexer` | transforma produtos e pedidos em textos curtos e grava na tabela FTS5 |
| `Retriever` | consulta o FTS5 e devolve os melhores trechos |
| `PromptBuilder` | monta o prompt com regras e contexto |
| `LlmClient` (interface) | contrato para falar com o LLM |
| `GroqLlmClient` (impl) | chamada HTTP ao Groq |
| `AskController` / `AskService` | entrada da pergunta e orquestração |

## Dados indexados

| Fonte | Exemplo de texto |
|---|---|
| Produto | `Produto: Pizza Calabresa. Categoria: Pizzas. Preço: R$ 29,90. Descrição: ...` |
| Pedido | `Pedido da mesa 5, cliente João, aberto, itens: 2x Pizza Calabresa. Total: R$ 59,80. Data: 2026-12-13` |

Nunca indexar senha, hash ou e-mail (regra 21).

## Tabela de busca (criada na Etapa 8)

```sql
-- Tabela virtual de busca de texto (FTS5): permite MATCH com ranking
CREATE VIRTUAL TABLE IF NOT EXISTS knowledge_fts USING fts5(
    source_type,   -- 'product' ou 'order'
    source_id UNINDEXED,
    content
);
```

A busca ordena por relevância (`ORDER BY rank`) e limita a poucos trechos (ex.: 5). Se o SQLite do container não tiver FTS5, a Etapa 8 usa `LIKE` como plano B e avisa.

## Prompt (regras fixas)

- Responder em português, curto e direto.
- Usar **somente** o contexto recebido.
- Se o contexto não tiver a resposta, dizer que não encontrou, sem inventar.
- Valores em reais (`R$ 29,90`).

## Cuidados

- Perguntas de "total vendido" precisam de número exato: a Etapa 8 calcula esses totais em SQL e entrega o resultado pronto ao LLM, em vez de pedir que ele some.
- Falha do Groq -> **502** com mensagem amigável.
- Testes usam um `LlmClient` falso, sem chamar a internet.
- Evolução futura (fora do escopo): embeddings e busca vetorial.
