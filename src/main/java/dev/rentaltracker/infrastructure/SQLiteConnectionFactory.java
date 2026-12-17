package dev.rentaltracker.infrastructure;

import dev.rentaltracker.repository.exception.DatabaseOpenException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import org.sqlite.SQLiteConfig;

public final class SQLiteConnectionFactory {
    public Connection open(String jdbcUrl) throws SQLException {
        // Let Xerial configure the connection before handing it to repositories.
        var config = new SQLiteConfig();
        config.enforceForeignKeys(true);
        try {
            return DriverManager.getConnection(jdbcUrl, config.toProperties());
        } catch (SQLException cause) {
            throw new DatabaseOpenException("Failed to open database", cause);
        }
    }
}
