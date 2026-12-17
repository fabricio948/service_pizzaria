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

-- Índice de busca textual (FTS5) usado pelo RAG do POST /ask
CREATE VIRTUAL TABLE IF NOT EXISTS knowledge_fts USING fts5(
    source_type,
    source_id UNINDEXED,
    content
);
