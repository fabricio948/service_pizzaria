# Projeto — Autenticação e permissões

Abordagem simples: usamos do Spring Security **apenas** o módulo de criptografia (`spring-security-crypto`) para o BCrypt. O framework completo (`spring-boot-starter-security`) **não** é usado — a autenticação é feita por um **interceptor** que lê o token e checa a permissão. Assim o fluxo fica explícito no código, em vez de escondido em configuração: fácil de ler e de explicar.

## Peças

| Peça | Função |
|---|---|
| `PasswordHasher` (interface + impl BCrypt) | gerar e comparar hash de senha |
| `TokenService` (interface + impl JWT) | gerar e validar token |
| `AuthInterceptor` | roda antes do controller nas rotas protegidas |
| `@AdminOnly` (anotação simples) | marca o endpoint que exige `ADMIN` |
| `Role` (enum) | `STAFF`, `ADMIN`, com `canManageCatalog()` |

## Fluxo

1. `POST /session` valida e-mail e senha e devolve o token.
2. Nas rotas protegidas o interceptor lê `Authorization: Bearer <token>`.
3. Token ausente, inválido ou expirado -> **401**.
4. Token válido -> o `user_id` (campo `sub` do JWT) fica disponível ao controller.
5. Rota `@AdminOnly` -> busca o usuário, e se `!role.canManageCatalog()` -> **403**.

Ordem importa: primeiro autentica (401), depois autoriza (403).

## Cabeçalho Authorization

O formato oficial é `Authorization: Bearer <token>`, com um único `Bearer` e o JWT sem aspas. Para não quebrar clientes que enviam o token com formatação diferente, o `AuthInterceptor` tolera espaços extras, `Bearer` repetido (`Bearer Bearer <token>`), variação de maiúsculas em `Bearer` e aspas em volta do token. Em todos os casos o JWT continua sendo validado (assinatura e expiração) — token ausente, inválido, expirado ou de outro segredo continua devolvendo **401**.

No frontend, guarde o token em `localStorage`/`sessionStorage` e envie em `Authorization: Bearer <token>`. As páginas do front precisam ser servidas pela mesma origem HTTP (não `file://`), senão o navegador não compartilha o storage entre elas e o token não chega às rotas protegidas.

## Token

- `sub` = id do usuário; claims extras: name, email.
- Validade: 2 horas.
- Segredo vem de `JWT_SECRET` no `.env` (mínimo 32 caracteres, gerado novo, nunca o do projeto antigo).

## Rotas públicas

`POST /user`, `POST /session`, `GET /health`. Todas as demais exigem token.

## Dependências previstas (confirmar na Etapa 4)

- `spring-security-crypto`: só o módulo de criptografia do Spring Security, usado para o BCrypt. O framework completo (`spring-boot-starter-security`) **não** é adicionado.
- `jjwt`: biblioteca leve para gerar e validar o JWT.
