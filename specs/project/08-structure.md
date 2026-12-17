# Projeto — Estrutura, fluxo e responsabilidade de cada arquivo

Guia para não misturar responsabilidades. **Só criar arquivos listados aqui.** Se precisar de outro, avisar o Fabricio antes e atualizar este arquivo.

Pacote base: `com.pizzaria`. Caminho: `src/main/java/com/pizzaria/`.

## Documentação da raiz

| Arquivo | Responsabilidade |
|---|---|
| `README.md` | visão curta do projeto: stack, status, como rodar, estrutura e o que já está disponível (endpoints, comandos, dependências); **atualizar ao fim de cada etapa** |

## Fluxo de uma requisição

```
Cliente (HTTP)
   │
   ▼
AuthInterceptor ───────────► 401 (sem token / token inválido)
   │  (rotas protegidas; @AdminOnly -> 403)
   ▼
Controller ── valida o request (Bean Validation) ──► 400
   │  chama
   ▼
Service (interface -> impl) ── aplica as regras de negócio
   │  usa                      lança NotFound / Conflict / ...
   ├──► Repository (interface -> impl) ── SQL via JdbcClient ──► SQLite
   ├──► Mapper ── entidade <-> DTO (e BigDecimal <-> centavos)
   └──► ImageStorage / LlmClient ── serviços externos (Cloudinary / Groq)
   │
   ▼
Controller devolve o DTO de resposta + código HTTP (200 / 201)

Qualquer exceção ──► GlobalExceptionHandler ──► JSON de erro padrão
```

Regra de dependência: `controller -> service -> repository`. Controller nunca fala com repository. Service nunca conhece HTTP.

## Pastas e responsabilidades

| Pasta | Responsabilidade | Não pode conter |
|---|---|---|
| `config/` | criar beans e ligar configurações | regra de negócio |
| `controller/` | receber HTTP, validar entrada, chamar o service, devolver DTO e código | SQL, regra de negócio |
| `service/` | contratos (interfaces) das regras de negócio | detalhes de implementação |
| `service/impl/` | implementação das regras de negócio | HTTP, SQL |
| `repository/` | contratos (interfaces) de acesso ao banco | SQL |
| `repository/impl/` | SQL com `JdbcClient` e `RowMapper` | regra de negócio |
| `mapper/` | converter entidade <-> DTO | acesso a banco |
| `dto/request/` | records de entrada | lógica |
| `dto/response/` | records de saída | lógica |
| `model/` | entidades e enums | acesso a banco, HTTP |
| `security/` | hash de senha, token JWT, interceptor, `@AdminOnly` | regra de negócio de pedidos |
| `storage/` | upload de imagem (interface + Cloudinary) | regra de negócio |
| `exception/` | exceções de domínio e handler global | regra de negócio |
| `rag/` | indexar, buscar e montar prompt para o LLM | endpoints de pedidos |

## Arquivos por etapa

### Etapa 2 — Esqueleto

| Arquivo | Responsabilidade |
|---|---|
| `PizzariaApplication` | ponto de entrada que sobe o Spring Boot |
| `controller/HealthController` | `GET /health`, confirma que a API está de pé |

### Etapa 3 — Banco

| Arquivo | Responsabilidade |
|---|---|
| `config/DatabaseConfig` | conexão SQLite, `PRAGMA foreign_keys = ON`, executa o `schema.sql` |
| `resources/schema.sql` | criação das tabelas e índices |
| `resources/application.yml` | porta, caminho do banco e leitura das variáveis do `.env` |

### Etapa 4 — Usuários e login

| Arquivo | Responsabilidade |
|---|---|
| `model/Role` | enum `STAFF` / `ADMIN` com `canManageCatalog()` |
| `model/User` | entidade usuário |
| `dto/request/CreateUserRequest`, `LoginRequest` | entrada de cadastro e login |
| `dto/response/UserResponse`, `LoginResponse` | saída (sem senha) |
| `mapper/UserMapper` | `User` <-> DTOs |
| `repository/UserRepository` + `impl/JdbcUserRepository` | SQL de usuários |
| `service/UserService` + `impl/UserServiceImpl` | cadastro (e-mail único) e detalhe do usuário |
| `service/AuthService` + `impl/AuthServiceImpl` | login: confere senha e gera token |
| `security/PasswordHasher` + `BcryptPasswordHasher` | gerar e comparar hash |
| `security/TokenService` + `JwtTokenService` | gerar e validar JWT |
| `security/AuthInterceptor` | exige token nas rotas protegidas |
| `security/AdminOnly` | anotação que marca rota de admin |
| `config/WebConfig` | registra o interceptor e o CORS (origens, métodos e cabeçalhos permitidos) |
| `controller/UserController` | `POST /user`, `GET /me` |
| `controller/AuthController` | `POST /session` |
| `exception/*` e `GlobalExceptionHandler` | exceções de domínio e JSON de erro padrão (as demais nascem quando a etapa precisar) |

### Etapa 5 — Categorias

| Arquivo | Responsabilidade |
|---|---|
| `model/Category`, `dto/.../Category*`, `mapper/CategoryMapper` | dados e conversão |
| `repository/CategoryRepository` + `impl/JdbcCategoryRepository` | SQL de categorias |
| `service/CategoryService` + `impl/CategoryServiceImpl` | criar e listar |
| `controller/CategoryController` | `POST /category`, `GET /category` |

### Etapa 6 — Produtos

| Arquivo | Responsabilidade |
|---|---|
| `model/Product`, `dto/.../Product*`, `dto/response/MessageResponse`, `mapper/ProductMapper` | dados; **conversão `BigDecimal` <-> centavos só aqui** |
| `repository/ProductRepository` + `impl/JdbcProductRepository` | SQL de produtos |
| `storage/ImageStorage` + `CloudinaryImageStorage` | envia imagem e devolve a URL |
| `config/CloudinaryConfig` | bean do Cloudinary com as variáveis do `.env` |
| `service/ProductService` + `impl/ProductServiceImpl` | criar, listar, desativar (soft delete), listar por categoria |
| `controller/ProductController` | `/product`, `/products`, `/category/product` |

### Etapa 7 — Pedidos

| Arquivo | Responsabilidade |
|---|---|
| `model/Order`, `model/Item` | entidades |
| `dto/.../Order*`, `Item*`, `AddItemRequest` etc. | entrada e saída de pedidos |
| `mapper/OrderMapper` | pedido e itens <-> DTOs; total com `BigDecimal` |
| `repository/OrderRepository` + `impl`, `ItemRepository` + `impl` | SQL de pedidos e itens |
| `service/OrderService` + `impl` | criar, listar, detalhar, enviar, finalizar, deletar |
| `service/OrderItemService` + `impl` | adicionar e remover item |
| `controller/OrderController` | os 8 endpoints de pedido |

### CORS (transversal, antes da Etapa 8)

| Arquivo | Responsabilidade |
|---|---|
| `config/WebConfig` (já existe) | libera CORS para o frontend (origens, métodos e cabeçalhos) |
| `security/AuthInterceptor` (já existe) | deixa o preflight `OPTIONS` passar sem token |
| `config/CorsConfigTest` (teste) | preflight sem token e rota protegida com cabeçalho CORS |

### Etapa 8 — LLM e RAG

| Arquivo | Responsabilidade |
|---|---|
| `rag/KnowledgeIndexer` | transforma produtos e pedidos em textos e grava no FTS5 |
| `rag/Retriever` | busca os trechos mais relevantes |
| `rag/PromptBuilder` | monta o prompt com regras e contexto |
| `rag/LlmClient` + `GroqLlmClient` | fala com o Groq |
| `config/LlmConfig` | variáveis do Groq |
| `service/AskService` + `impl` | orquestra busca, prompt e resposta |
| `controller/AskController` | `POST /ask` |
| `dto/request/AskRequest`, `dto/response/AskResponse` | entrada e saída |

## Testes

Em `src/test/java/com/pizzaria/`, espelhando as pastas de `main`. Cada etapa traz os testes dela. Serviços externos (Cloudinary, Groq) são **sempre falsos** nos testes.
