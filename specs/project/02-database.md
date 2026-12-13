# Projeto — Banco de dados (SQLite)

Arquivo do banco: `data/app.db` (fora do git). Esquema em `src/main/resources/schema.sql`, executado na subida (`CREATE TABLE IF NOT EXISTS`).

## Particularidades do SQLite

| Assunto | Como tratamos |
|---|---|
| Chave estrangeira desligada por padrão | `PRAGMA foreign_keys = ON;` em toda conexão |
| Sem tipo boolean | `INTEGER` com `CHECK (col IN (0,1))`; `0` falso, `1` verdadeiro |
| Sem tipo decimal | preço em `INTEGER` de centavos (`price_cents`) |
| Sem tipo data | `TEXT` em ISO-8601, via `datetime('now')` |
| Sem UUID nativo | `TEXT`, gerado no Java com `UUID.randomUUID()` |
| `table` é palavra reservada | coluna chama `table_number` |

## Tabelas

```sql
-- Usuários do sistema (STAFF ou ADMIN)
CREATE TABLE IF NOT EXISTS users (
    id         TEXT PRIMARY KEY,
    name       TEXT NOT NULL,
    email      TEXT NOT NULL UNIQUE,              -- e-mail único (regra 1)
    password   TEXT NOT NULL,                     -- hash BCrypt
    role       TEXT NOT NULL DEFAULT 'STAFF' CHECK (role IN ('STAFF','ADMIN')),
    created_at TEXT NOT NULL DEFAULT (datetime('now')),
    updated_at TEXT NOT NULL DEFAULT (datetime('now'))
);

-- Categorias do cardápio (ex.: Pizzas, Bebidas)
CREATE TABLE IF NOT EXISTS categories (
    id         TEXT PRIMARY KEY,
    name       TEXT NOT NULL,
    created_at TEXT NOT NULL DEFAULT (datetime('now')),
    updated_at TEXT NOT NULL DEFAULT (datetime('now'))
);

-- Produtos; apagar categoria apaga os produtos (CASCADE)
CREATE TABLE IF NOT EXISTS products (
    id          TEXT PRIMARY KEY,
    name        TEXT NOT NULL,
    price_cents INTEGER NOT NULL CHECK (price_cents >= 0),
    description TEXT NOT NULL,
    banner      TEXT NOT NULL,                    -- URL da imagem no Cloudinary
    disabled    INTEGER NOT NULL DEFAULT 0 CHECK (disabled IN (0,1)),  -- soft delete
    category_id TEXT NOT NULL REFERENCES categories(id) ON DELETE CASCADE,
    created_at  TEXT NOT NULL DEFAULT (datetime('now')),
    updated_at  TEXT NOT NULL DEFAULT (datetime('now'))
);

-- Pedidos; draft = rascunho, status = fechado
CREATE TABLE IF NOT EXISTS orders (
    id           TEXT PRIMARY KEY,
    table_number INTEGER NOT NULL CHECK (table_number > 0),
    status       INTEGER NOT NULL DEFAULT 0 CHECK (status IN (0,1)),
    draft        INTEGER NOT NULL DEFAULT 1 CHECK (draft IN (0,1)),
    name         TEXT NOT NULL DEFAULT '',
    created_at   TEXT NOT NULL DEFAULT (datetime('now')),
    updated_at   TEXT NOT NULL DEFAULT (datetime('now'))
);

-- Itens de um pedido; apagar o pedido apaga os itens (CASCADE)
CREATE TABLE IF NOT EXISTS items (
    id         TEXT PRIMARY KEY,
    amount     INTEGER NOT NULL CHECK (amount > 0),
    order_id   TEXT NOT NULL REFERENCES orders(id)   ON DELETE CASCADE,
    product_id TEXT NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    created_at TEXT NOT NULL DEFAULT (datetime('now')),
    updated_at TEXT NOT NULL DEFAULT (datetime('now'))
);

-- Índices nas chaves estrangeiras, para buscas por pedido/categoria
CREATE INDEX IF NOT EXISTS idx_products_category ON products(category_id);
CREATE INDEX IF NOT EXISTS idx_items_order       ON items(order_id);
```

A tabela de busca do RAG (FTS5) é definida na Etapa 8, em `07-llm-rag.md`.

## Regras do repository

- Sempre `JdbcClient` com **parâmetros nomeados** (`:email`), nunca concatenar texto no SQL.
- Cada método tem um comentário curto explicando o SQL.
- `updated_at` é atualizado no `UPDATE` com `datetime('now')`.
- Linhas viram objetos do `model` por um `RowMapper` simples no próprio repository.
