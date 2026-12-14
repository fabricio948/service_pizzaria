package com.pizzaria.repository.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.pizzaria.model.Item;
import com.pizzaria.repository.ItemRepository;

// SQL da tabela items
@Repository
public class JdbcItemRepository implements ItemRepository {

    private static final String SELECT_COLUMNS =
            "SELECT id, amount, order_id, product_id FROM items";
    private static final RowMapper<Item> ITEM_ROW_MAPPER = JdbcItemRepository::mapRow;

    private final JdbcClient jdbcClient;

    public JdbcItemRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public void insert(Item item) {
        // Insere novo item; created_at/updated_at usam o padrão do banco
        jdbcClient.sql("""
                INSERT INTO items (id, amount, order_id, product_id)
                VALUES (:id, :amount, :orderId, :productId)
                """)
                .param("id", item.getId())
                .param("amount", item.getAmount())
                .param("orderId", item.getOrderId())
                .param("productId", item.getProductId())
                .update();
    }

    @Override
    public Optional<Item> findById(String id) {
        // Busca item pelo id
        return jdbcClient.sql(SELECT_COLUMNS + " WHERE id = :id")
                .param("id", id)
                .query(ITEM_ROW_MAPPER)
                .optional();
    }

    @Override
    public List<Item> findByOrderId(String orderId) {
        // Lista os itens de um pedido na ordem de criação
        return jdbcClient.sql(SELECT_COLUMNS + " WHERE order_id = :orderId ORDER BY created_at, id")
                .param("orderId", orderId)
                .query(ITEM_ROW_MAPPER)
                .list();
    }

    @Override
    public void deleteById(String id) {
        // Remove um item do pedido
        jdbcClient.sql("DELETE FROM items WHERE id = :id")
                .param("id", id)
                .update();
    }

    private static Item mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new Item(
                rs.getString("id"),
                rs.getInt("amount"),
                rs.getString("order_id"),
                rs.getString("product_id")
        );
    }
}
