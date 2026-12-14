package com.pizzaria.repository.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.pizzaria.mapper.ProductMapper;
import com.pizzaria.model.Product;
import com.pizzaria.repository.ProductRepository;

// SQL da tabela products
@Repository
public class JdbcProductRepository implements ProductRepository {

    private static final String SELECT_COLUMNS =
            "SELECT id, name, price_cents, description, banner, disabled, category_id FROM products";

    private final JdbcClient jdbcClient;
    private final ProductMapper productMapper;
    private final RowMapper<Product> productRowMapper;

    public JdbcProductRepository(JdbcClient jdbcClient, ProductMapper productMapper) {
        this.jdbcClient = jdbcClient;
        this.productMapper = productMapper;
        this.productRowMapper = (rs, rowNum) -> mapRow(rs);
    }

    @Override
    public void insert(Product product) {
        // Insere novo produto; disabled começa 0 (ativo)
        jdbcClient.sql("""
                INSERT INTO products (id, name, price_cents, description, banner, disabled, category_id)
                VALUES (:id, :name, :priceCents, :description, :banner, :disabled, :categoryId)
                """)
                .param("id", product.getId())
                .param("name", product.getName())
                .param("priceCents", productMapper.toPriceCents(product.getPrice()))
                .param("description", product.getDescription())
                .param("banner", product.getBanner())
                .param("disabled", product.isDisabled() ? 1 : 0)
                .param("categoryId", product.getCategoryId())
                .update();
    }

    @Override
    public Optional<Product> findById(String id) {
        // Busca produto pelo id
        return jdbcClient.sql(SELECT_COLUMNS + " WHERE id = :id")
                .param("id", id)
                .query(productRowMapper)
                .optional();
    }

    @Override
    public List<Product> findByDisabled(boolean disabled) {
        // Lista produtos filtrando pelo flag disabled
        return jdbcClient.sql(SELECT_COLUMNS + " WHERE disabled = :disabled ORDER BY name")
                .param("disabled", disabled ? 1 : 0)
                .query(productRowMapper)
                .list();
    }

    @Override
    public List<Product> findActiveByCategoryId(String categoryId) {
        // Lista produtos ativos de uma categoria
        return jdbcClient.sql(
                SELECT_COLUMNS + " WHERE category_id = :categoryId AND disabled = 0 ORDER BY name")
                .param("categoryId", categoryId)
                .query(productRowMapper)
                .list();
    }

    @Override
    public void disable(String id) {
        // Soft delete: marca como inativo sem apagar o registro
        jdbcClient.sql("""
                UPDATE products
                SET disabled = 1, updated_at = datetime('now')
                WHERE id = :id
                """)
                .param("id", id)
                .update();
    }

    private Product mapRow(ResultSet rs) throws SQLException {
        return new Product(
                rs.getString("id"),
                rs.getString("name"),
                productMapper.toPrice(rs.getInt("price_cents")),
                rs.getString("description"),
                rs.getString("banner"),
                rs.getInt("disabled") == 1,
                rs.getString("category_id")
        );
    }
}
