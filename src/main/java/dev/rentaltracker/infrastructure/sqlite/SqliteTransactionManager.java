package dev.rentaltracker.infrastructure.sqlite;

import dev.rentaltracker.repository.Transactions;
import dev.rentaltracker.infrastructure.SqliteExceptionTranslator;
import java.sql.*;
import java.util.function.Supplier;

public record SqliteTransactionManager(Connection connection) implements Transactions {
    // Reserve the write lock before checking availability or creating the first owner.
    @Override public <T> T write(Supplier<T> operation) {
        try (var statement = connection.createStatement()) {
            statement.execute("BEGIN IMMEDIATE");
            try {
                T result = operation.get();
                statement.execute("COMMIT");
                return result;
            } catch (SQLException | RuntimeException | Error failure) {
                try {
                    statement.execute("ROLLBACK");
                } catch (SQLException rollback) {
                    failure.addSuppressed(rollback);
                }
                throw failure;
            }
        } catch (SQLException e) {
            throw new SqliteExceptionTranslator().translate(e, "transaction");
        }
    }
}
