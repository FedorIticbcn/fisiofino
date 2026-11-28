package com.fisiofino.database;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

public class Connexio {

    private static HikariDataSource dataSource;

    public static void iniciaConnexio() throws IOException {
        Properties properties = new Properties();

        try (InputStream input = Connexio.class
                .getClassLoader()
                .getResourceAsStream("conn.properties")) {

            if (input == null) {
                throw new IOException("No s'ha trobat conn.properties");
            }

            properties.load(input);
        }

        HikariConfig config = new HikariConfig();

        config.setJdbcUrl(properties.getProperty("DB_URL"));
        config.setUsername(properties.getProperty("DB_USER"));
        config.setPassword(properties.getProperty("DB_PASSWORD"));

        config.setMaximumPoolSize(Integer.parseInt(
                properties.getProperty("DB_MAX_POOL", "4")
        ));

        config.setPoolName("FisiofinoPool");

        dataSource = new HikariDataSource(config);

        // Comprovem que la connexio funciona.
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute("SELECT 1");
            System.out.println("Connexio PostgreSQL correcta!");

        } catch (SQLException e) {
            tancaConnexio();
            throw new IOException(
                    "Error de connexio a PostgreSQL: " + e.getMessage(),
                    e
            );
        }
    }

    public static Connection getConnexio() throws SQLException {
        if (dataSource == null || dataSource.isClosed()) {
            throw new SQLException("El pool de connexions no esta iniciat");
        }

        return dataSource.getConnection();
    }

    public static void tancaConnexio() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
    }
}

