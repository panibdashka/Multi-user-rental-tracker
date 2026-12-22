package dev.rentaltracker.infrastructure;

import java.sql.Statement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.nio.file.Files;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import dev.rentaltracker.repository.exception.RepositoryException;
import org.junit.jupiter.api.Test;

public class DatabaseInitializerTest {
    
    @Test 
    void shouldCreateTables() throws SQLException{
        SQLiteConnectionFactory factory = new SQLiteConnectionFactory(); 
        DatabaseInitializer initializer = new DatabaseInitializer();

        try(Connection connection = factory.open("jdbc:sqlite:" + tempDir.resolve("test.db"))){
            initializer.initialize(connection);

            try(Statement statement = connection.createStatement()){
                ResultSet resultSet = statement.executeQuery("SELECT name FROM sqlite_master WHERE type = 'table'");
                HashSet <String> tableNames = new HashSet<>();

                while(resultSet.next()){
                    String name = resultSet.getString(1);
                    tableNames.add(name);
                }

                assertTrue(tableNames.contains("users"));
                assertTrue(tableNames.contains("listed_items"));
                assertTrue(tableNames.contains("rentals"));

                int size = tableNames.size();
                assertEquals(3, size);
            }
        }
    }

    @Test 
    void shouldAllowRepeatedInitialization() throws SQLException{
        SQLiteConnectionFactory factory = new SQLiteConnectionFactory();
        DatabaseInitializer initializer = new DatabaseInitializer();

        try(Connection connection = factory.open("jdbc:sqlite:" + tempDir.resolve("test.db"))){
            initializer.initialize(connection);
            initializer.initialize(connection);
        }

    }

    @Test
    void shouldPreserveExistingData() throws SQLException{
        SQLiteConnectionFactory factory = new SQLiteConnectionFactory();
        DatabaseInitializer initializer = new DatabaseInitializer();

        try(Connection connection = factory.open("jdbc:sqlite:" + tempDir.resolve("test.db"))){
            initializer.initialize(connection);
            
            try(Statement statement = connection.createStatement()){
                statement.executeUpdate("INSERT INTO users (username, password) VALUES ('Alex', 'hash')");
            }

            initializer.initialize(connection);

            try(Statement statement = connection.createStatement()){
                ResultSet resultSet = statement.executeQuery("SELECT username FROM users");
                assertTrue(resultSet.next());
                assertEquals("Alex", resultSet.getString("username"));
            }

        }

    }

    @Test
    void shouldNotCloseConnection() throws SQLException{
    SQLiteConnectionFactory factory = new SQLiteConnectionFactory();
    DatabaseInitializer initializer = new DatabaseInitializer();

    try(Connection connection = factory.open("jdbc:sqlite:" + tempDir.resolve("test.db"))){
        initializer.initialize(connection);
        assertFalse(connection.isClosed());
        }
    }

    @Test
    void shouldThrowRepositoryException() throws SQLException{
        SQLiteConnectionFactory factory = new SQLiteConnectionFactory();
        DatabaseInitializer initializer = new DatabaseInitializer();

        Connection connection = factory.open("jdbc:sqlite:" + tempDir.resolve("test.db"));
        connection.close();
        try { 
            initializer.initialize(connection);
            fail("Expected RepositoryException");
        }catch (RepositoryException e){
            assertInstanceOf(SQLException.class, e.getCause());
        }
    }

    @Test 
    void shouldPreserveDataAfterReopeningDatabase() throws SQLException {
        Path dbPath = tempDir.resolve("test.db");
        String jdbcUrl = "jdbc:sqlite:" + dbPath.toAbsolutePath();

        SQLiteConnectionFactory factory = new SQLiteConnectionFactory();
        DatabaseInitializer initializer = new DatabaseInitializer();
        
        assertFalse(Files.exists(dbPath));
        try(Connection connection = factory.open(jdbcUrl)){
            assertTrue(Files.exists(dbPath));
            initializer.initialize(connection);

            try(Statement statement = connection.createStatement()){
                int a = statement.executeUpdate("INSERT INTO users (username, password) VALUES ('Alex', 'hash')");
                assertEquals(1, a);
            }

        }

        try(Connection connection = factory.open(jdbcUrl)){
            initializer.initialize(connection);

            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery("SELECT username FROM users");
            
            assertTrue(resultSet.next());
            String username = resultSet.getString("username");
            assertEquals("Alex", username);
        }
    }

    @TempDir
    Path tempDir;
}