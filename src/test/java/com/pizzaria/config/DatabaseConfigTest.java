package com.pizzaria.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

// Confere que o banco abre, as tabelas nascem e o foreign_keys fica ligado
@SpringBootTest
class DatabaseConfigTest {

    private static final Path DATABASE_FILE = createTempDatabaseFile();

    @DynamicPropertySource
    static void databasePath(DynamicPropertyRegistry registry) {
        registry.add("app.database.path", () -> DATABASE_FILE.toString());
        registry.add("app.security.jwt.secret", () -> "test-secret-used-only-in-tests-0123456789");
    }

    @Autowired
    private DataSource dataSource;

    @Test
    void createsSchemaTables() throws Exception {
        List<String> tables = new ArrayList<>();
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(
                     "SELECT name FROM sqlite_master WHERE type = 'table' ORDER BY name")) {
            while (rs.next()) {
                tables.add(rs.getString("name"));
            }
        }

        assertTrue(tables.containsAll(
                List.of("users", "categories", "products", "orders", "items")));
    }

    @Test
    void enablesForeignKeysOnConnection() throws Exception {
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery("PRAGMA foreign_keys")) {
            assertTrue(rs.next());
            assertEquals(1, rs.getInt(1));
        }
    }

    private static Path createTempDatabaseFile() {
        try {
            return Files.createTempDirectory("pizzaria-test-").resolve("test.db");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
