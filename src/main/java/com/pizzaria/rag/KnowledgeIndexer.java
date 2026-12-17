package com.pizzaria.rag;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

// Transforma produtos e pedidos em textos curtos e recarrega a tabela FTS5
@Component
public class KnowledgeIndexer {

    private static final Locale PT_BR = Locale.of("pt", "BR");

    private final JdbcClient jdbcClient;

    public KnowledgeIndexer(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    // Reconstrói o índice antes de cada pergunta (base pequena, fica sempre atual)
    public void reindex() {
        jdbcClient.sql("DELETE FROM knowledge_fts").update();
        indexProducts();
        indexOrders();
    }

    private void indexProducts() {
        // Só produtos ativos; categoria entra pelo join
        List<ProductRow> products = jdbcClient.sql("""
                SELECT p.id, p.name, c.name AS category_name, p.price_cents, p.description
                FROM products p
                JOIN categories c ON c.id = p.category_id
                WHERE p.disabled = 0
                ORDER BY p.name
                """)
                .query((rs, rowNum) -> new ProductRow(
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getString("category_name"),
                        rs.getInt("price_cents"),
                        rs.getString("description")))
                .list();

        for (ProductRow product : products) {
            String content = "Produto: " + product.name()
                    + ". Categoria: " + product.categoryName()
                    + ". Preço: " + formatMoney(product.priceCents())
                    + ". Descrição: " + product.description();
            insert("product", product.id(), content);
        }
    }

    private void indexOrders() {
        List<OrderRow> orders = jdbcClient.sql("""
                SELECT id, table_number, name, status, date(created_at) AS order_date
                FROM orders
                ORDER BY created_at DESC
                """)
                .query((rs, rowNum) -> new OrderRow(
                        rs.getString("id"),
                        rs.getInt("table_number"),
                        rs.getString("name"),
                        rs.getInt("status") == 1,
                        rs.getString("order_date")))
                .list();

        for (OrderRow order : orders) {
            List<OrderItemRow> items = jdbcClient.sql("""
                    SELECT p.name, i.amount, p.price_cents
                    FROM items i
                    JOIN products p ON p.id = i.product_id
                    WHERE i.order_id = :orderId
                    """)
                    .param("orderId", order.id())
                    .query((rs, rowNum) -> new OrderItemRow(
                            rs.getString("name"),
                            rs.getInt("amount"),
                            rs.getInt("price_cents")))
                    .list();

            long totalCents = items.stream()
                    .mapToLong(item -> (long) item.amount() * item.priceCents())
                    .sum();
            String itemsText = items.isEmpty()
                    ? "nenhum"
                    : String.join(", ", items.stream()
                            .map(item -> item.amount() + "x " + item.name())
                            .toList());
            String clientName = order.name() == null || order.name().isBlank()
                    ? "não informado"
                    : order.name();

            String content = "Pedido da mesa " + order.tableNumber()
                    + ", cliente " + clientName
                    + ", " + (order.status() ? "fechado" : "aberto")
                    + ", itens: " + itemsText
                    + ". Total: " + formatMoney(totalCents)
                    + ". Data: " + order.date();
            insert("order", order.id(), content);
        }
    }

    private void insert(String sourceType, String sourceId, String content) {
        jdbcClient.sql("""
                INSERT INTO knowledge_fts (source_type, source_id, content)
                VALUES (:sourceType, :sourceId, :content)
                """)
                .param("sourceType", sourceType)
                .param("sourceId", sourceId)
                .param("content", content)
                .update();
    }

    private String formatMoney(long cents) {
        BigDecimal value = BigDecimal.valueOf(cents).movePointLeft(2).setScale(2, RoundingMode.HALF_UP);
        return String.format(PT_BR, "R$ %.2f", value);
    }

    private record ProductRow(String id, String name, String categoryName, int priceCents,
                              String description) {
    }

    private record OrderRow(String id, int tableNumber, String name, boolean status, String date) {
    }

    private record OrderItemRow(String name, int amount, int priceCents) {
    }
}
