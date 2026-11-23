// OWNER: Database developer (SQLite / Repository)
// GITLAB ISSUE(S): Implement database connection and exception handling
// STATUS: TODO SKELETON - NOT IMPLEMENTED. Implement in a feature branch and add tests.

package dev.rentaltracker.infrastructure;

import java.sql.Connection;
import java.sql.SQLException;

public final class SQLiteConnectionFactory {
    public Connection open(String jdbcUrl) throws SQLException {
        // TODO: Open using DriverManager; enable PRAGMA foreign_keys = ON
        // on EVERY connection; report connection failures as typed exceptions.
        throw new UnsupportedOperationException("TODO: Implement SQLite connection factory");
    }
}
