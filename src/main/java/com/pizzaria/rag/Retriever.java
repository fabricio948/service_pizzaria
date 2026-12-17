package com.pizzaria.rag;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

// Busca trechos relevantes no FTS5 e calcula totais exatos em SQL
@Component
public class Retriever {

    private static final int MAX_SNIPPETS = 5;
    private static final Locale PT_BR = Locale.of("pt", "BR");

    private final JdbcClient jdbcClient;

    public Retriever(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public List<String> search(String question) {
        String matchQuery = toMatchQuery(question);
        if (matchQuery.isBlank()) {
            return List.of();
        }

        // Busca por relevância (rank) e limita a poucos trechos
        return jdbcClient.sql("""
                SELECT content
                FROM knowledge_fts
                WHERE knowledge_fts MATCH :query
                ORDER BY rank
                LIMIT :limit
                """)
                .param("query", matchQuery)
                .param("limit", MAX_SNIPPETS)
                .query(String.class)
                .list();
    }

    public String exactTotals() {
        // Vendas de hoje: pedidos fechados criados hoje
        Totals sales = jdbcClient.sql("""
                SELECT COUNT(DISTINCT o.id) AS orders_count,
                       COALESCE(SUM(i.amount * p.price_cents), 0) AS total_cents
                FROM orders o
                JOIN items i ON i.order_id = o.id
                JOIN products p ON p.id = i.product_id
                WHERE o.status = 1 AND date(o.created_at) = date('now')
                """)
                .query((rs, rowNum) -> new Totals(rs.getInt("orders_count"), rs.getLong("total_cents")))
                .single();
        Totals open = jdbcClient.sql("""
                SELECT COUNT(DISTINCT o.id) AS orders_count,
                       COALESCE(SUM(i.amount * p.price_cents), 0) AS total_cents
                FROM orders o
                LEFT JOIN items i ON i.order_id = o.id
                LEFT JOIN products p ON p.id = i.product_id
                WHERE o.status = 0
                """)
                .query((rs, rowNum) -> new Totals(rs.getInt("orders_count"), rs.getLong("total_cents")))
                .single();

        return "Totais exatos calculados pelo banco:\n"
                + "- Vendas de hoje (pedidos fechados): " + formatMoney(sales.totalCents())
                + " em " + sales.ordersCount() + " pedido(s).\n"
                + "- Pedidos abertos: " + open.ordersCount() + " pedido(s), total atual "
                + formatMoney(open.totalCents()) + ".";
    }

    private String toMatchQuery(String question) {
        if (question == null) {
            return "";
        }
        // Cada termo entre aspas evita erro de sintaxe no MATCH
        return Arrays.stream(question.toLowerCase(PT_BR).split("[^\\p{L}\\p{N}]+"))
                .filter(term -> term.length() >= 2)
                .map(term -> "\"" + term.replace("\"", "") + "\"")
                .collect(Collectors.joining(" OR "));
    }

    private String formatMoney(long cents) {
        BigDecimal value = BigDecimal.valueOf(cents).movePointLeft(2).setScale(2, RoundingMode.HALF_UP);
        return String.format(PT_BR, "R$ %.2f", value);
    }

    private record Totals(int ordersCount, long totalCents) {
    }
}
