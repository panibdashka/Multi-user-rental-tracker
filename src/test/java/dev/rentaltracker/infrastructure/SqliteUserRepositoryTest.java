package dev.rentaltracker.infrastructure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import dev.rentaltracker.domain.User;
import dev.rentaltracker.infrastructure.sqlite.SqliteUserRepository;

public class SqliteUserRepositoryTest {
    @org.junit.jupiter.api.io.TempDir java.nio.file.Path tempDir;

    @Test
    void shouldFindUserById() throws SQLException {

        SQLiteConnectionFactory factory = new SQLiteConnectionFactory();
        DatabaseInitializer initializer = new DatabaseInitializer();

        try (
                Connection connection = factory.open("jdbc:sqlite:" + tempDir.resolve("test.db"))) {
            initializer.initialize(connection);

            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate(
                        "INSERT INTO users (id, username, created_at) VALUES (1, 'Alex', '2026-12-11 12:00')");
            }

            SqliteUserRepository repository = new SqliteUserRepository(connection);

            Optional<User> result = repository.findById(1);

            assertTrue(result.isPresent());
            User user = result.get();

            assertEquals(1, user.getId());
            assertEquals("Alex", user.getUsername());
            assertEquals(LocalDateTime.of(2026, 12, 11, 12, 0), user.getCreatedAt());
        }
    }

    @Test
    void shouldNotFindUserById() throws SQLException {

        SQLiteConnectionFactory factory = new SQLiteConnectionFactory();
        DatabaseInitializer initializer = new DatabaseInitializer();

        try (Connection connection = factory.open("jdbc:sqlite:" + tempDir.resolve("test.db"))) {
            initializer.initialize(connection);

            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate(
                        "INSERT INTO users (id, username, created_at) VALUES (1, 'Alex', '2026-12-11 12:00')");
            }

            SqliteUserRepository repository = new SqliteUserRepository(connection);

            Optional<User> result = repository.findById(2);
            assertTrue(result.isEmpty());
        }
    }

    @Test
    void shouldFindUserByUsername() throws SQLException {

        SQLiteConnectionFactory factory = new SQLiteConnectionFactory();
        DatabaseInitializer initializer = new DatabaseInitializer();

        try (Connection connection = factory.open("jdbc:sqlite:" + tempDir.resolve("test.db"))) {
            initializer.initialize(connection);

            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate(
                        "INSERT INTO users (id, username, created_at) VALUES (1, 'Alex', '2026-12-11 12:00')");
                statement.executeUpdate(
                        "INSERT INTO users (id, username, created_at) VALUES (2, 'Max', '2026-12-11 13:00')");
            }

            SqliteUserRepository repository = new SqliteUserRepository(connection);

            Optional<User> result = repository.findByUsername("Max");
            assertTrue(result.isPresent());
            User user = result.get();
            assertEquals(2, user.getId());
            assertEquals("Max", user.getUsername());
            assertEquals(LocalDateTime.of(2026, 12, 11, 13, 0), user.getCreatedAt());
        }
    }

    @Test
    void shouldNotFindUserByUsername() throws SQLException {

        SQLiteConnectionFactory factory = new SQLiteConnectionFactory();
        DatabaseInitializer initializer = new DatabaseInitializer();

        try (Connection connection = factory.open("jdbc:sqlite:" + tempDir.resolve("test.db"))) {
            initializer.initialize(connection);

            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate(
                        "INSERT INTO users (id, username, created_at) VALUES (1, 'Alex', '2026-12-11 12:00')");
            }

            SqliteUserRepository repository = new SqliteUserRepository(connection);

            Optional<User> result = repository.findByUsername("Max");
            assertTrue(result.isEmpty());
        }
    }


    @Test
    void shouldFindPrimaryOwner() throws SQLException {

        SQLiteConnectionFactory factory = new SQLiteConnectionFactory();
        DatabaseInitializer initializer = new DatabaseInitializer();

        try (Connection connection = factory.open("jdbc:sqlite:" + tempDir.resolve("test.db"))) {
            initializer.initialize(connection);

            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate(
                        "INSERT INTO users (id, username, created_at) VALUES (1, 'Alex', '2026-12-11 12:00')");
                statement.executeUpdate(
                        "INSERT INTO users (id, username, created_at) VALUES (2, 'Max', '2026-12-11 13:00')");
            }

            SqliteUserRepository repository = new SqliteUserRepository(connection);

            Optional<User> result = repository.findPrimaryOwner();
            assertTrue(result.isPresent());

            User owner = result.get();
            assertEquals(1, owner.getId());
            assertEquals("Alex", owner.getUsername());
            assertEquals(LocalDateTime.of(2026, 12, 11, 12, 0), owner.getCreatedAt());
        }
    }
}