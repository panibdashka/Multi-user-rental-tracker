package dev.rentaltracker;

import dev.rentaltracker.infrastructure.*;
import dev.rentaltracker.infrastructure.sqlite.*;
import dev.rentaltracker.logging.StructuredLogger;
import dev.rentaltracker.service.PasswordHasher;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Path;
import java.sql.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

public abstract class DatabaseTest {
    @TempDir protected Path directory;
    protected Connection db;
    protected SqliteUserRepository users;
    protected SqliteItemRepository items;
    protected SqliteRentalRepository rentals;
    protected SqliteTransactionManager tx;
    protected StringWriter logText;
    protected StructuredLogger log;
    // Low cost keeps the suite fast; production uses the default cost.
    protected final PasswordHasher hasher = new BcryptPasswordHasher(4);

    @BeforeEach protected void open() throws SQLException {
        db = new SQLiteConnectionFactory().open("jdbc:sqlite:" + directory.resolve("test.db"));
        new DatabaseInitializer().initialize(db);
        users = new SqliteUserRepository(db);
        items = new SqliteItemRepository(db);
        rentals = new SqliteRentalRepository(db);
        tx = new SqliteTransactionManager(db);
        logText = new StringWriter();
        log = new StructuredLogger(new PrintWriter(logText, true), java.time.Clock.systemUTC());
    }

    protected String scalar(String sql) throws SQLException {
        try (var s = db.createStatement(); var result = s.executeQuery(sql)) {
            Assertions.assertTrue(result.next());
            return result.getString(1);
        }
    }

    /** A user with a placeholder hash, for tests that are not about passwords. */
    protected dev.rentaltracker.domain.User user(String name) { return users.create(name, "hash"); }

    @AfterEach protected void close() throws SQLException { db.close(); }
}
