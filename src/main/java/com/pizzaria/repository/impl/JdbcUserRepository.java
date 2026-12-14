package com.pizzaria.repository.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import com.pizzaria.model.Role;
import com.pizzaria.model.User;
import com.pizzaria.repository.UserRepository;

// SQL da tabela users
@Repository
public class JdbcUserRepository implements UserRepository {

    private static final RowMapper<User> USER_ROW_MAPPER = JdbcUserRepository::mapRow;

    private final JdbcClient jdbcClient;

    public JdbcUserRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public void insert(User user) {
        // Insere novo usuário; created_at/updated_at usam o padrão do banco
        jdbcClient.sql("""
                INSERT INTO users (id, name, email, password, role)
                VALUES (:id, :name, :email, :password, :role)
                """)
                .param("id", user.getId())
                .param("name", user.getName())
                .param("email", user.getEmail())
                .param("password", user.getPassword())
                .param("role", user.getRole().name())
                .update();
    }

    @Override
    public Optional<User> findById(String id) {
        // Busca usuário pelo id
        return jdbcClient.sql(
                "SELECT id, name, email, password, role, created_at FROM users WHERE id = :id")
                .param("id", id)
                .query(USER_ROW_MAPPER)
                .optional();
    }

    @Override
    public Optional<User> findByEmail(String email) {
        // Busca usuário pelo e-mail (coluna única)
        return jdbcClient.sql(
                "SELECT id, name, email, password, role, created_at FROM users WHERE email = :email")
                .param("email", email)
                .query(USER_ROW_MAPPER)
                .optional();
    }

    private static User mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new User(
                rs.getString("id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("password"),
                Role.valueOf(rs.getString("role")),
                rs.getString("created_at")
        );
    }
}
