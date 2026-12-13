# Projeto — Entrada, saída e erros

## DTOs (todos `record`)

Entrada (`dto/request`) e saída (`dto/response`) ficam separadas. A entidade nunca sai direto na API.

| Request | Campos | Validação |
|---|---|---|
| `CreateUserRequest` | name, email, password | name >= 3, email válido, password >= 6 |
| `LoginRequest` | email, password | email válido, password >= 6 |
| `CreateCategoryRequest` | name | name >= 3 |
| `CreateProductRequest` | name, price (`BigDecimal`), description, categoryId | todos obrigatórios, price >= 0 |
| `CreateOrderRequest` | table (int), name (opcional) | table > 0 |
| `AddItemRequest` | orderId, productId, amount | todos obrigatórios, amount > 0 |
| `SendOrderRequest` | orderId, name | obrigatórios |
| `FinishOrderRequest` | orderId | obrigatório |
| `AskRequest` | question | não vazia, máx. 500 caracteres |

| Response | Campos |
|---|---|
| `UserResponse` | id, name, email, role, createdAt (**nunca** password) |
| `LoginResponse` | id, name, email, role, token |
| `CategoryResponse` | id, name |
| `ProductResponse` | id, name, price (`BigDecimal`), description, banner, disabled, categoryId |
| `OrderResponse` | id, table, name, draft, status, createdAt |
| `OrderDetailResponse` | dados do pedido + lista de `ItemResponse` |
| `ItemResponse` | id, amount, product (`ProductResponse` resumido) |
| `MessageResponse` | message |
| `AskResponse` | answer |

## Nomes no JSON

`snake_case` em **query params e campos de entrada** para manter compatibilidade com o projeto de referência (`category_id`, `order_id`, `product_id`, `item_id`). Respostas seguem `camelCase`.

## Preço

- Entrada/saída: número decimal, ex.: `29.90`.
- Banco: centavos inteiros (`2990`).
- A conversão `BigDecimal <-> centavos` acontece **somente** no mapper (`movePointRight(2)` / `movePointLeft(2)`, com `setScale(2, RoundingMode.HALF_UP)`).

## Formato de erro (único para toda a API)

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Pedido não encontrado",
  "timestamp": "2026-12-13T08:30:00Z"
}
```

Erro de validação acrescenta a lista de campos:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Dados inválidos",
  "fields": [{ "field": "email", "message": "e-mail inválido" }],
  "timestamp": "2026-12-13T08:30:00Z"
}
```

Mensagens de erro ao usuário em **português**.

## Exceções de domínio -> código HTTP

| Exceção | HTTP |
|---|---|
| `ValidationException` / `MethodArgumentNotValidException` | 400 |
| `UnauthorizedException` | 401 |
| `ForbiddenException` | 403 |
| `NotFoundException` | 404 |
| `ConflictException` | 409 |
| `ExternalServiceException` | 502 |
| qualquer outra | 500 (mensagem genérica; detalhe só no log) |

Uma única classe `GlobalExceptionHandler` (`@RestControllerAdvice`) faz essa tradução. Services lançam exceções, nunca montam resposta HTTP.
