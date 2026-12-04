// OWNER: Database developer (SQLite / Repository)
// GITLAB ISSUE(S): Design SQLite schema and ER diagram; Implement database connection and exception handling
// STATUS: TODO SKELETON - NOT IMPLEMENTED. Implement in a feature branch and add tests.

package dev.rentaltracker.infrastructure;

import java.nio.charset.StandardCharsets;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.Statement;

import dev.rentaltracker.repository.exception.RepositoryException;

import java.sql.SQLException;

public final class DatabaseInitializer {
    public void initialize(Connection connection) {
        //  Apply schema.sql safely on repeated application launches.
        try (InputStream inputStream = DatabaseInitializer.class.getResourceAsStream("/schema.sql")) {

            if (inputStream == null) {
                throw new RepositoryException("schema.sql not found");
            }

            byte[] data = inputStream.readAllBytes();
            String input = new String(data, StandardCharsets.UTF_8);

            if (input.isBlank()) {
                throw new RepositoryException("schema.sql is empty");
            }

            String[] sqlStatements = input.split(";");

            try (Statement statement = connection.createStatement()) {
                for (String sqlStatement : sqlStatements) {
                    if (!sqlStatement.isBlank()) {
                        statement.execute(sqlStatement);
                    }
                }
            } catch (SQLException e) {
                throw new RepositoryException("Failed to initialize database", e);
            }

        } catch (IOException e) {
            throw new RepositoryException("Failed to read schema.sql", e);
        }

        // Do not silently ignore malformed migrations or SQL failures.
    }
}
