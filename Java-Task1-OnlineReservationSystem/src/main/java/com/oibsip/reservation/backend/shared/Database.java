package com.oibsip.reservation.backend.shared;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.sqlite.SQLiteConfig;

/** Small JDBC helper. Every query goes through a PreparedStatement. */
public final class Database {
    @FunctionalInterface
    public interface RowMapper<T> {
        T map(ResultSet row) throws SQLException;
    }

    private final String url;

    public Database(String url) {
        this.url = url;
        try (Connection connection = connect(); Statement statement = connection.createStatement()) {
            statement.executeUpdate(readSchema());
            addMissingColumn(statement, "role", "TEXT NOT NULL DEFAULT 'USER'");
            addMissingColumn(statement, "full_name", "TEXT NOT NULL DEFAULT ''");
        } catch (SQLException e) {
            throw new DatabaseException(e);
        }
    }

    public <T> List<T> query(String sql, RowMapper<T> mapper, Object... params) {
        try (Connection connection = connect(); PreparedStatement statement = prepare(connection, sql, params);
                ResultSet rows = statement.executeQuery()) {
            List<T> results = new ArrayList<>();
            while (rows.next()) results.add(mapper.map(rows));
            return results;
        } catch (SQLException e) {
            throw new DatabaseException(e);
        }
    }

    /** Returns the number of rows changed. */
    public int update(String sql, Object... params) {
        try (Connection connection = connect(); PreparedStatement statement = prepare(connection, sql, params)) {
            return statement.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException(e);
        }
    }

    /** Upgrades a users table that an earlier version of the application created. */
    private static void addMissingColumn(Statement statement, String column, String type) throws SQLException {
        try (ResultSet found = statement.executeQuery(
                "SELECT 1 FROM pragma_table_info('users') WHERE name = '" + column + "'")) {
            if (found.next()) return;
        }
        statement.executeUpdate("ALTER TABLE users ADD COLUMN " + column + " " + type);
    }

    private Connection connect() throws SQLException {
        SQLiteConfig config = new SQLiteConfig();
        config.enforceForeignKeys(true);
        return DriverManager.getConnection(url, config.toProperties());
    }

    private static PreparedStatement prepare(Connection connection, String sql, Object... params) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(sql);
        for (int i = 0; i < params.length; i++) statement.setObject(i + 1, params[i]);
        return statement;
    }

    private static String readSchema() {
        try (InputStream in = Database.class.getResourceAsStream("/schema.sql")) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("schema.sql is missing from the application", e);
        }
    }
}
