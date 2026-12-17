package dev.rentaltracker.infrastructure.sqlite;

import dev.rentaltracker.infrastructure.SqliteExceptionTranslator;
import dev.rentaltracker.repository.exception.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

abstract class SqliteRows<T> {
    private final Connection connection;

    SqliteRows(Connection connection) { this.connection = connection; }

    abstract T map(ResultSet row) throws SQLException;

    static LocalDateTime time(String value) {
        return LocalDateTime.parse(value.replace(' ', 'T'));
    }

    private PreparedStatement prepare(String sql) throws SQLException {
        return connection.prepareStatement(sql);
    }

    private void bind(PreparedStatement statement, Object[] args) throws SQLException {
        for (int i = 0; i < args.length; i++) statement.setObject(i + 1, args[i]);
    }

    List<T> query(String sql, Object... args) {
        try (var statement = prepare(sql)) {
            bind(statement, args);
            try (var rows = statement.executeQuery()) {
                List<T> result = new ArrayList<>();
                while (rows.next()) {
                    try {
                        result.add(map(rows));
                    } catch (SQLException | RuntimeException e) {
                        throw new MappingException("Invalid stored record", e);
                    }
                }
                return result;
            }
        } catch (SQLException e) {
            throw new SqliteExceptionTranslator().translate(e, "reading or creating record");
        }
    }

    void update(String sql, Object... args) {
        try (var statement = prepare(sql)) {
            bind(statement, args);
            if (statement.executeUpdate() != 1) throw new RecordNotFoundException("Record no longer available");
        } catch (SQLException e) {
            throw new SqliteExceptionTranslator().translate(e, "updating record");
        }
    }
}
