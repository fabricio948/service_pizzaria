package com.pizzaria.repository.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.pizzaria.model.Order;
import com.pizzaria.repository.OrderRepository;

// SQL da tabela orders
@Repository
public class JdbcOrderRepository implements OrderRepository {

    private static final String SELECT_COLUMNS =
            "SELECT id, table_number, name, draft, status, created_at FROM orders";
    private static final RowMapper<Order> ORDER_ROW_MAPPER = JdbcOrderRepository::mapRow;

    private final JdbcClient jdbcClient;

    public JdbcOrderRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public void insert(Order order) {
        // Insere novo pedido; created_at/updated_at usam o padrão do banco
        jdbcClient.sql("""
                INSERT INTO orders (id, table_number, name, draft, status)
                VALUES (:id, :tableNumber, :name, :draft, :status)
                """)
                .param("id", order.getId())
                .param("tableNumber", order.getTableNumber())
                .param("name", order.getName())
                .param("draft", order.isDraft() ? 1 : 0)
                .param("status", order.isStatus() ? 1 : 0)
                .update();
    }

    @Override
    public Optional<Order> findById(String id) {
        // Busca pedido pelo id
        return jdbcClient.sql(SELECT_COLUMNS + " WHERE id = :id")
                .param("id", id)
                .query(ORDER_ROW_MAPPER)
                .optional();
    }

    @Override
    public List<Order> findAll() {
        // Lista todos os pedidos, dos mais recentes para os mais antigos
        return jdbcClient.sql(SELECT_COLUMNS + " ORDER BY created_at DESC")
                .query(ORDER_ROW_MAPPER)
                .list();
    }

    @Override
    public List<Order> findByDraft(boolean draft) {
        // Lista pedidos filtrando por rascunho
        return jdbcClient.sql(SELECT_COLUMNS + " WHERE draft = :draft ORDER BY created_at DESC")
                .param("draft", draft ? 1 : 0)
                .query(ORDER_ROW_MAPPER)
                .list();
    }

    @Override
    public void updateSent(String id, String name) {
        // Envia o pedido: sai do rascunho e grava o nome do cliente
        jdbcClient.sql("""
                UPDATE orders
                SET draft = 0, name = :name, updated_at = datetime('now')
                WHERE id = :id
                """)
                .param("id", id)
                .param("name", name)
                .update();
    }

    @Override
    public void finish(String id) {
        // Fecha o pedido (status = 1)
        jdbcClient.sql("""
                UPDATE orders
                SET status = 1, updated_at = datetime('now')
                WHERE id = :id
                """)
                .param("id", id)
                .update();
    }

    @Override
    public void delete(String id) {
        // Apaga o pedido; os itens somem em cascata (foreign key ON DELETE CASCADE)
        jdbcClient.sql("DELETE FROM orders WHERE id = :id")
                .param("id", id)
                .update();
    }

    private static Order mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new Order(
                rs.getString("id"),
                rs.getInt("table_number"),
                rs.getString("name"),
                rs.getInt("draft") == 1,
                rs.getInt("status") == 1,
                rs.getString("created_at")
        );
    }
}
