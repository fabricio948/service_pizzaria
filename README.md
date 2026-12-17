# Pizzaria API

API REST de pizzaria em **Java 25 + Spring Boot**, com banco **SQLite**. Recriação de um projeto de referência em TypeScript, com um diferencial: consulta em linguagem natural sobre cardápio e pedidos (LLM + RAG).

## Stack

| Item | Tecnologia |
|---|---|
| Linguagem | Java 25 |
| Framework | Spring Boot 4.2.0 |
| Build | Maven |
| Banco | SQLite 3 (`JdbcClient`, SQL escrito à mão) |
| Auth | JWT + BCrypt |
| Imagens | Cloudinary |
| Frontend | CORS liberado (origens em `CORS_ALLOWED_ORIGINS`) |
| LLM do `POST /ask` | Groq (API no formato OpenAI) |
| RAG | busca de texto com SQLite FTS5 |
| Ambiente | Docker + DevContainer no VS Code |

## Status

Etapas 0 a 8 concluídas e com push. Os documentos pessoais de fechamento (`Dicas.md` e `Contexto.md`) ficam apenas locais, fora do git.
Roteiro completo e status em [`specs/project/00-overview.md`](specs/project/00-overview.md).

## Como rodar

1. Copie `.env.example` para `.env` e preencha os valores (o `.env` não vai para o git).
2. Abra a pasta no VS Code e use **Reopen in Container**.
3. Sempre que criar ou alterar uma variável no `.env`, recrie o container (**Dev Containers: Rebuild Container**; ou no host `docker compose up -d --force-recreate`) — o `env_file` só é lido na criação do container.
4. Dentro do container:

```bash
mvn test             # roda os testes
mvn spring-boot:run  # sobe a API na porta APP_PORT (padrão 8080)
```

Para conferir se a API está de pé:

```bash
curl http://localhost:8080/health
# {"status":"ok"}
```

## Endpoints disponíveis

| Método | Rota | Acesso | O que faz |
|---|---|---|---|
| GET | `/health` | público | confirma que a API está de pé |
| POST | `/user` | público | cadastra usuário (`name`, `email`, `password`); nasce `STAFF`; **201** |
| POST | `/session` | público | login (`email`, `password`); devolve token JWT; **200** |
| GET | `/me` | logado | dados do usuário do token (`Authorization: Bearer <token>`) |
| POST | `/category` | admin | cria categoria (`name`, mínimo 3 caracteres); **201** |
| GET | `/category` | logado | lista todas as categorias; **200** |
| POST | `/product` | admin | cria produto via multipart (`name`, `price`, `description`, `category_id`, `file` JPEG/PNG/GIF até 5 MB); **201** |
| GET | `/products` | logado | lista produtos; `?disabled=false` (padrão) ou `true`; **200** |
| DELETE | `/product` | admin | soft delete do produto (`?product_id=`); **200** |
| GET | `/category/product` | logado | lista produtos ativos da categoria (`?category_id=`); **200** |
| POST | `/order` | logado | cria pedido (`table`, `name` opcional); nasce rascunho; **201** |
| GET | `/orders` | logado | lista pedidos; filtro opcional `?draft=`; **200** |
| POST | `/order/add` | logado | adiciona item (`order_id`, `product_id`, `amount`); **201** |
| DELETE | `/order/remove` | logado | remove item (`?item_id=`); **200** |
| GET | `/order/detail` | logado | pedido com itens e total (`?order_id=`); **200** |
| PUT | `/order/send` | logado | sai do rascunho e grava o nome (`order_id`, `name`); **200** |
| PUT | `/order/finish` | logado | fecha o pedido (`order_id`); **200** |
| DELETE | `/order` | logado | exclui pedido e itens (`?order_id=`); **200** |
| POST | `/ask` | logado | pergunta em linguagem natural (`question`, até 500 caracteres) sobre cardápio e pedidos; usa RAG + Groq; **200** |

Exemplo rápido de cadastro e login:

```bash
curl -X POST http://localhost:8080/user \
  -H 'Content-Type: application/json' \
  -d '{"name":"Maria","email":"maria@exemplo.com","password":"123456"}'

curl -X POST http://localhost:8080/session \
  -H 'Content-Type: application/json' \
  -d '{"email":"maria@exemplo.com","password":"123456"}'
```

Rotas logadas exigem `Authorization: Bearer <token>`; token expira em 2 horas. Rotas de admin respondem **403** para usuários `STAFF`.

## CORS e acesso pelo frontend

A API aceita requisições de um frontend em outra origem (outra porta, host ou máquina):

- Origens permitidas: variável `CORS_ALLOWED_ORIGINS` do `.env`, separadas por vírgula. O padrão é `*` (qualquer origem); para restringir, ex.: `CORS_ALLOWED_ORIGINS=http://localhost:5173`.
- Métodos: `GET`, `POST`, `PUT`, `DELETE`, `OPTIONS`. Cabeçalhos: `Authorization` e `Content-Type`.
- O preflight `OPTIONS` passa sem token; as rotas protegidas continuam exigindo `Authorization: Bearer <token>`. Não usamos cookies, então credentials não são necessárias.
- A API escuta em `0.0.0.0` e o `docker-compose.yml` publica `APP_PORT` no host: o front acessa `http://<host>:<APP_PORT>`.
- Depois de alterar `CORS_ALLOWED_ORIGINS`, recrie o container.
- **Sirva o frontend por HTTP** (ex.: `python3 -m http.server 5500` ou a extensão Live Server) e abra por `http://localhost:...`. Não abra as páginas por `file://`: o navegador isola o `localStorage` por origem, o token salvo no login não é visto pelo dashboard e as rotas protegidas respondem 401.

Detalhes em [`specs/project/03-endpoints.md`](specs/project/03-endpoints.md).

## Estrutura

- `src/main/java/com/pizzaria/` — código da aplicação (controllers, services, repositories...)
- `src/test/java/com/pizzaria/` — testes
- `specs/` — especificações do ambiente (`specs/env/`) e do projeto (`specs/project/`)
- `data/` — banco SQLite local (fora do git)
- `.devcontainer/` e `docker-compose.yml` — ambiente de desenvolvimento
- `CLAUDE.md` — regras de trabalho do projeto

## Banco de dados

SQLite em `data/app.db`, criado automaticamente na subida da aplicação a partir de `src/main/resources/schema.sql` (tabelas `users`, `categories`, `products`, `orders`, `items` e a tabela virtual `knowledge_fts` do FTS5). Todo `CREATE` usa `IF NOT EXISTS`, então subir várias vezes é seguro. Conexões da aplicação abrem com `PRAGMA foreign_keys = ON`.

## Perguntas com LLM (`POST /ask`)

Antes de responder, a API recarrega o índice FTS5 com produtos ativos e pedidos (sem e-mail, senha ou hash), busca até 5 trechos relevantes para a pergunta e calcula em SQL os totais exatos de vendas de hoje e de pedidos abertos. O contexto e a pergunta vão para o Groq, que responde só com base nesses dados. Falha do Groq responde **502**.

Variáveis usadas (já no `.env`): `GROQ_API_KEY`, `GROQ_BASE_URL` e `GROQ_MODEL`. Depois de mudar alguma delas, recrie o container. Testes usam um `LlmClient` falso, sem internet.

```bash
curl -X POST http://localhost:8080/ask \
  -H "Authorization: Bearer <token>" \
  -H 'Content-Type: application/json' \
  -d '{"question":"Qual pizza tem calabresa?"}'
# {"answer":"..."}
```

## Documentação

Regras de negócio, banco, endpoints, autenticação, LLM/RAG e etapas ficam em `specs/project/`. Comece por `specs/project/00-overview.md`.

- [`cronograma_requisição.md`](cronograma_requisição.md) — passo a passo de requisições no Bruno.
