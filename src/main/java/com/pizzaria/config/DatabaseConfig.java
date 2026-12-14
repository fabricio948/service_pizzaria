package com.pizzaria.config;

import java.nio.file.Files;
import java.nio.file.Path;

import javax.sql.DataSource;

import org.sqlite.SQLiteConfig;
import org.sqlite.SQLiteDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

// Configura a conexão SQLite e cria as tabelas na subida
@Configuration
public class DatabaseConfig {

    private static final String SCHEMA_FILE = "schema.sql";

    @Bean
    public DataSource dataSource(@Value("${app.database.path}") String databasePath) {
        SQLiteConfig config = new SQLiteConfig();
        // SQLite desliga FK por padrão; liga em toda conexão
        config.enforceForeignKeys(true);

        SQLiteDataSource dataSource = new SQLiteDataSource(config);
        dataSource.setUrl("jdbc:sqlite:" + databasePath);

        createDirectoryIfNeeded(databasePath);
        runSchema(dataSource);
        return dataSource;
    }

    @Bean
    public JdbcClient jdbcClient(DataSource dataSource) {
        return JdbcClient.create(dataSource);
    }

    // Garante que a pasta do banco (data/) existe antes de abrir o arquivo
    private void createDirectoryIfNeeded(String databasePath) {
        Path parent = Path.of(databasePath).toAbsolutePath().getParent();
        try {
            Files.createDirectories(parent);
        } catch (Exception e) {
            throw new IllegalStateException("Não foi possível criar a pasta do banco: " + parent, e);
        }
    }

    // Executa o schema.sql (todo CREATE é IF NOT EXISTS, seguro repetir)
    private void runSchema(SQLiteDataSource dataSource) {
        ResourceDatabasePopulator populator =
                new ResourceDatabasePopulator(new ClassPathResource(SCHEMA_FILE));
        populator.execute(dataSource);
    }
}
