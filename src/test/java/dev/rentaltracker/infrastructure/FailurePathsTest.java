package dev.rentaltracker.infrastructure;

import dev.rentaltracker.DatabaseTest;
import dev.rentaltracker.repository.exception.*;
import java.io.*;
import java.sql.SQLException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FailurePathsTest extends DatabaseTest {
    @Test void requiresReadableSchema() throws Exception {
        var initializer = new DatabaseInitializer();
        assertThrows(RepositoryException.class, () -> initializer.initialize(db, null));
        assertThrows(RepositoryException.class, () -> initializer.initialize(db, InputStream.nullInputStream()));
        var closed = InputStream.nullInputStream();
        closed.close();
        var error = assertThrows(RepositoryException.class, () -> initializer.initialize(db, closed));
        assertInstanceOf(IOException.class, error.getCause());
        assertEquals("UNAVAILABLE", error.code());
    }

    @Test void ignoredInsertCannotMasqueradeAsSuccess() throws Exception {
        try (var s = db.createStatement()) {
            s.execute("CREATE TRIGGER skip BEFORE INSERT ON users BEGIN SELECT RAISE(IGNORE); END");
        }
        assertThrows(RepositoryException.class, () -> users.create("guest"));
        assertEquals("0", scalar("SELECT count(*) FROM users"));
    }

    @Test void preservesCauseWhenSqliteAlreadyRolledBack() throws Exception {
        try (var s = db.createStatement()) {
            s.execute("CREATE TRIGGER abort_write BEFORE INSERT ON users BEGIN SELECT RAISE(ROLLBACK,'stop'); END");
        }
        var error = assertThrows(RepositoryException.class, () -> tx.write(() -> users.create("guest")));
        assertInstanceOf(SQLException.class, error.getCause());
        assertInstanceOf(SQLException.class, error.getSuppressed()[0]);
        assertEquals("0", scalar("SELECT count(*) FROM users"));
    }
}
