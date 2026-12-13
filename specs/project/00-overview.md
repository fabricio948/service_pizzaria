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
| LLM | Groq (API compatível com a da OpenAI) |
| RAG | busca de texto com SQLite FTS5 |
| Ambiente | Docker + DevContainer no VS Code |

## Estrutura de pastas (alvo)

```
pizzaria-java/
├── CLAUDE.md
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

## Etapas

Status: `[ ]` pendente, `[~]` em andamento, `[x]` pronta (testada, commitada, push feito pelo dono).

| # | Etapa | Entrega | Critério de pronto | Status |
|---|---|---|---|---|
| 0 | Documentação | repo, `CLAUDE.md`, `specs/` | commits `docs:` feitos | [~] |
| 1a | Ambiente: arquivos (Claude Code no host) | `.devcontainer/`, `docker-compose.yml`, `.env.example`; Docker validado no host | arquivos commitados; dono abre com "Reopen in Container" | [ ] |
| 1b | Ambiente: checklist (Claude Code dentro do container) | Java 25, Maven, SQLite, portas, `.env`, banco e Claude Code verificados | checklist de `specs/env/01-container.md` verde | [ ] |
| 2 | Esqueleto Spring Boot | `pom.xml`, app sobe, `GET /health` | container sobe + 1 teste passa | [ ] |
| 3 | Banco | `schema.sql`, conexão SQLite, `foreign_keys` ligado | tabelas criadas + teste de conexão | [ ] |
| 4 | Usuários e login | `POST /user`, `POST /session`, `GET /me`, JWT, BCrypt | testes de cadastro, login e 401 | [ ] |
| 5 | Categorias | `POST /category` (admin), `GET /category` | testes de 201, 401 e 403 | [ ] |
| 6 | Produtos | upload Cloudinary, `POST/GET/DELETE /product(s)`, `GET /category/product` | testes + soft delete | [ ] |
| 7 | Pedidos | os 8 endpoints de pedido e itens | fluxo completo testado | [ ] |
| 8 | LLM + RAG | `POST /ask` | resposta usando dados do cardápio e pedidos | [ ] |
| 9 | Fechamento | `Dicas.md` e `Contexto.md` do novo projeto | dono revisa | [ ] |

## Regra de avanço

Seguir `specs/env/03-workflow.md`: commit, explicação, parar, esperar o push do dono.
