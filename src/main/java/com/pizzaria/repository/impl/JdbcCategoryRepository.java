package com.pizzaria.repository.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.pizzaria.model.Category;
import com.pizzaria.repository.CategoryRepository;

// SQL da tabela categories
@Repository
public class JdbcCategoryRepository implements CategoryRepository {

    private static final RowMapper<Category> CATEGORY_ROW_MAPPER = JdbcCategoryRepository::mapRow;

    private final JdbcClient jdbcClient;

    public JdbcCategoryRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public void insert(Category category) {
        // Insere nova categoria; created_at/updated_at usam o padrão do banco
        jdbcClient.sql("""
                INSERT INTO categories (id, name)
                VALUES (:id, :name)
                """)
                .param("id", category.getId())
                .param("name", category.getName())
                .update();
    }

    @Override
    public Optional<Category> findById(String id) {
        // Busca categoria pelo id (usado para validar produto)
        return jdbcClient.sql("SELECT id, name FROM categories WHERE id = :id")
                .param("id", id)
                .query(CATEGORY_ROW_MAPPER)
                .optional();
    }

    @Override
    public List<Category> findAll() {
        // Lista todas as categorias em ordem alfabética
        return jdbcClient.sql("SELECT id, name FROM categories ORDER BY name")
                .query(CATEGORY_ROW_MAPPER)
                .list();
    }

    private static Category mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new Category(
                rs.getString("id"),
                rs.getString("name")
        );
    }
}
