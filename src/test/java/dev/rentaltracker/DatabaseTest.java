package dev.rentaltracker;

import dev.rentaltracker.infrastructure.*;
import dev.rentaltracker.infrastructure.sqlite.*;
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

    @BeforeEach protected void open() throws SQLException {
        db = new SQLiteConnectionFactory().open("jdbc:sqlite:" + directory.resolve("test.db"));
        new DatabaseInitializer().initialize(db);
        users = new SqliteUserRepository(db);
        items = new SqliteItemRepository(db);
        rentals = new SqliteRentalRepository(db);
        tx = new SqliteTransactionManager(db);
    }

    protected String scalar(String sql) throws SQLException {
        try (var s = db.createStatement(); var result = s.executeQuery(sql)) {
            Assertions.assertTrue(result.next());
            return result.getString(1);
        }
    }

    @AfterEach protected void close() throws SQLException { db.close(); }
}
