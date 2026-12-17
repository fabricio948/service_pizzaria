# Projeto — Visão geral e etapas

API REST de pizzaria (usuários, categorias, produtos, pedidos e itens), recriação em Java 25 do projeto de referência em TypeScript (Express + Prisma + MySQL), com a mesma lógica. Novidade: consulta interativa com LLM + RAG.

## Stack

| Item | Escolha |
|---|---|
| Linguagem | Java 25 |
| Framework | Spring Boot (versão confirmada na Etapa 2) |
| Banco | SQLite3 com `JdbcClient` (SQL escrito à mão) |
| Auth | JWT + BCrypt |
| Imagens | Cloudinary |
| Frontend | CORS liberado via `CORS_ALLOWED_ORIGINS` |
| LLM | Groq (API compatível com a da OpenAI) |
| RAG | busca de texto com SQLite FTS5 |
| Ambiente | Docker + DevContainer no VS Code |

## Estrutura de pastas (alvo)

```
pizzaria-java/
├── CLAUDE.md
├── README.md
├── specs/{env,project}/
├── .devcontainer/{Dockerfile,devcontainer.json}
├── docker-compose.yml
├── .env  (fora do git)  /  .env.example
├── pom.xml
├── data/  (banco, fora do git)
└── src/
    ├── main/java/com/pizzaria/
    │   ├── PizzariaApplication.java
    │   ├── config/      beans, segurança, cloudinary
    │   ├── controller/  user, category, product, order, ask
    │   ├── service/     interfaces + impl/
    │   ├── repository/  interfaces + impl/ (SQL)
    │   ├── mapper/
    │   ├── dto/         records de request e response
    │   ├── model/       entidades e enums
    │   ├── security/    hash de senha, JWT, interceptor
    │   ├── storage/     upload de imagem (Cloudinary)
    │   ├── exception/   erros de domínio + handler global
    │   └── rag/         indexação, busca, cliente do LLM
    ├── main/resources/{application.yml, schema.sql}
    └── test/java/com/pizzaria/
```

## Variáveis do `.env`

Todas ficam no `.env` (fora do git); o `.env.example` repete só os nomes, sem valores.

| Grupo | Variáveis |
|---|---|
| Aplicação | `APP_PORT` (porta da API, ex.: 8080), `CORS_ALLOWED_ORIGINS` (origens do frontend, padrão `*`) |
| Auth | `JWT_SECRET` (mínimo 32 caracteres, gerado novo) |
| Cloudinary | `CLOUDINARY_CLOUD_NAME`, `CLOUDINARY_API_KEY`, `CLOUDINARY_API_SECRET` |
| Groq (LLM do `POST /ask`) | `GROQ_API_KEY`, `GROQ_BASE_URL`, `GROQ_MODEL` |
| Claude Code + DeepSeek | `ANTHROPIC_BASE_URL`, `ANTHROPIC_AUTH_TOKEN`, `ANTHROPIC_MODEL`, `ANTHROPIC_SMALL_FAST_MODEL`, `DISABLE_AUTOUPDATER` |

Os valores reais são só do dono e nunca vão para o git. O `docker-compose.yml` repassa o `.env` ao container para que a aplicação e o Claude Code usem as mesmas variáveis.

## Etapas

Status: `[ ]` pendente, `[~]` em andamento, `[x]` pronta (testada, commitada, push feito pelo dono).

| # | Etapa | Entrega | Critério de pronto | Status |
|---|---|---|---|---|
| 0 | Documentação | repo, `CLAUDE.md`, `specs/` | commits `docs:` feitos | [x] |
| 1a | Ambiente: arquivos (Claude Code no host) | `.devcontainer/`, `docker-compose.yml`, `.env.example`; Docker validado no host | arquivos commitados; dono abre com "Reopen in Container" | [x] |
| 1b | Ambiente: checklist (Claude Code dentro do container) | Java 25, Maven, SQLite, portas, `.env`, banco e Claude Code verificados | checklist de `specs/env/01-container.md` verde | [x] |
| 2 | Esqueleto Spring Boot | `pom.xml`, app sobe, `GET /health` | container sobe + 1 teste passa | [x] |
| 3 | Banco | `schema.sql`, conexão SQLite, `foreign_keys` ligado | tabelas criadas + teste de conexão | [x] |
| 4 | Usuários e login | `POST /user`, `POST /session`, `GET /me`, JWT, BCrypt | testes de cadastro, login e 401 | [x] |
| 5 | Categorias | `POST /category` (admin), `GET /category` | testes de 201, 401 e 403 | [x] |
| 6 | Produtos | upload Cloudinary, `POST/GET/DELETE /product(s)`, `GET /category/product` | testes + soft delete | [x] |
| 7 | Pedidos | os 8 endpoints de pedido e itens | fluxo completo testado | [x] |
| 8 | LLM + RAG | CORS para o frontend + `POST /ask` | preflight liberado; resposta usando dados do cardápio e pedidos | [ ] |
| 9 | Fechamento | `Dicas.md` e `Contexto.md` do novo projeto | dono revisa | [ ] |

## Regra de avanço

Seguir `specs/env/03-workflow.md`: commit, explicação, parar, esperar o push do dono.

A cada etapa: ler o `README.md` antes de começar e atualizá-lo ao terminar (status, comandos, endpoints, dependências).
