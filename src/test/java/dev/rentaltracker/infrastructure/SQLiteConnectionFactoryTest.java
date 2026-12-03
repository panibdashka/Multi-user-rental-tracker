package dev.rentaltracker.infrastructure;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;

import org.junit.jupiter.api.Test;

import dev.rentaltracker.repository.exception.DatabaseOpenException;

import static org.junit.jupiter.api.Assertions.*;

class SQLiteConnectionFactoryTest {

    @Test
    void shouldOpenConnection() throws SQLException {
        SQLiteConnectionFactory factory = new SQLiteConnectionFactory();

        try (Connection connection = factory.open("jdbc:sqlite::memory:")) {
            boolean closed = connection.isClosed();
            assertFalse(closed);
        }
    }

    @Test
    void shouldEnableForeignKeys() throws SQLException {
        SQLiteConnectionFactory factory = new SQLiteConnectionFactory();

        try (Connection connection = factory.open("jdbc:sqlite::memory:");
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery("PRAGMA foreign_keys")) {

            assertTrue(resultSet.next());
            assertEquals(1, resultSet.getInt(1));
        }
    }

    @Test
    void shouldEnableForeignKeysForEveryConnection() throws SQLException {
        SQLiteConnectionFactory factory = new SQLiteConnectionFactory();

        for (int i = 0; i < 3; i++) {
            try (Connection connection = factory.open("jdbc:sqlite::memory:");
                Statement statement = connection.createStatement();
                ResultSet resultSet = statement.executeQuery("PRAGMA foreign_keys")) {
                    
                assertTrue(resultSet.next());
                assertEquals(1, resultSet.getInt(1));
            }
        }
    }

    @Test
    void shouldThrowDatabaseOpenException() {
        SQLiteConnectionFactory factory = new SQLiteConnectionFactory();

        try {
            factory.open("invalid-jdbc-url");
            fail("Expected DatabaseOpenException");

            } catch (DatabaseOpenException e) {
                assertInstanceOf(SQLException.class, e.getCause());
        
            } catch (SQLException e) {
                fail("Unexpected SQLException", e);
    }
    }
}