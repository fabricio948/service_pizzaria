# Projeto — Endpoints e códigos HTTP

Mesmas 17 rotas do projeto de referência, agora com códigos HTTP padronizados. Legenda de acesso: **P** pública, **L** logado, **A** admin.

| # | Método | Rota | Acesso | Entrada | Sucesso |
|---|---|---|---|---|---|
| 1 | POST | `/user` | P | body JSON | **201** |
| 2 | POST | `/session` | P | body JSON | **200** |
| 3 | GET | `/me` | L | — | **200** |
| 4 | POST | `/category` | A | body JSON | **201** |
| 5 | GET | `/category` | L | — | **200** |
| 6 | POST | `/product` | A | multipart (`name`, `price`, `description`, `category_id`, `file`) | **201** |
| 7 | GET | `/products` | L | `?disabled=false` | **200** |
| 8 | DELETE | `/product` | A | `?product_id=` | **200** |
| 9 | GET | `/category/product` | L | `?category_id=` | **200** |
| 10 | POST | `/order` | L | body JSON | **201** |
| 11 | GET | `/orders` | L | `?draft=` (opcional) | **200** |
| 12 | POST | `/order/add` | L | body JSON | **201** |
| 13 | DELETE | `/order/remove` | L | `?item_id=` | **200** |
| 14 | GET | `/order/detail` | L | `?order_id=` | **200** |
| 15 | PUT | `/order/send` | L | body JSON | **200** |
| 16 | PUT | `/order/finish` | L | body JSON | **200** |
| 17 | DELETE | `/order` | L | `?order_id=` | **200** |
| + | GET | `/health` | P | — | **200** (Etapa 2) |
| + | POST | `/ask` | L | body JSON | **200** (Etapa 8) |

## Códigos HTTP usados

| Código | Quando |
|---|---|
| **200 OK** | leitura, atualização ou exclusão com sucesso |
| **201 Created** | criação com sucesso |
| **400 Bad Request** | dado inválido (validação) ou regra de negócio violada |
| **401 Unauthorized** | sem token, token inválido ou expirado, login errado |
| **403 Forbidden** | logado, mas sem permissão (precisa ser `ADMIN`) |
| **404 Not Found** | pedido, produto, categoria ou item não existe |
| **409 Conflict** | e-mail já cadastrado |
| **500 Internal Server Error** | falha inesperada (sem detalhes internos na resposta) |
| **502 Bad Gateway** | falha ao falar com serviço externo (Cloudinary ou Groq) |

## Ordem de uso (fluxo)

`POST /user` -> `POST /session` -> (token) -> categorias -> produtos -> `POST /order` -> `POST /order/add` (repetir) -> `GET /order/detail` -> `PUT /order/send` -> `PUT /order/finish` -> (opcional) `DELETE /order`.

## Cabeçalho de autenticação

`Authorization: Bearer <token>` em todas as rotas **L** e **A**. Detalhes em `05-auth.md`.
