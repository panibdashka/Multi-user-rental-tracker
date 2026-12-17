// OWNER: Database developer (SQLite / Repository)
// GITLAB ISSUE(S): Implement User and Item repositories
// STATUS: TODO SKELETON - NOT IMPLEMENTED. Implement in a feature branch and add tests.

package dev.rentaltracker.infrastructure.sqlite;

import dev.rentaltracker.domain.User;
import dev.rentaltracker.infrastructure.SqliteExceptionTranslator;
import dev.rentaltracker.repository.UserRepository;
import dev.rentaltracker.repository.exception.MappingException;
import dev.rentaltracker.repository.exception.RepositoryException;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Optional;

public final class SqliteUserRepository implements UserRepository {

    private final Connection connection;

    public SqliteUserRepository(Connection connection) {
        this.connection = connection;
    }

    @Override
    public Optional<User> findById(long id) {
        // TODO: PreparedStatement + correct mapping / typed error handling.
        String sql = "SELECT * FROM users WHERE id = ?";

        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setLong(1, id);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {

                if (resultSet.next()) {
                    User user = mapUser(resultSet);
                    return Optional.of(user);
                }

            }

            return Optional.empty();

        } catch (SQLException e) {
            SqliteExceptionTranslator translator = new SqliteExceptionTranslator();
            throw translator.translate(e, "Finding user by ID");
        }
    }

    @Override
    public Optional<User> findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";

        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, username);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {

                if (resultSet.next()) {
                    User user = mapUser(resultSet);
                    return Optional.of(user);
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            SqliteExceptionTranslator translator = new SqliteExceptionTranslator();
            throw translator.translate(e, "Finding user by username");
        }
    }

    @Override
    public Optional<User> findPrimaryOwner() {
        // TODO: Agree first-run owner identity with Team Lead.
        Optional<User> owner = findById(1);
        return  owner;
    }

    @Override
    public User create(String username) {

        String sql = "INSERT INTO users(username) VALUES (?) RETURNING *";

        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, username);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {

                if (resultSet.next()) {
                    User user = mapUser(resultSet);
                    return user;
                }
                
                throw new RepositoryException("No user returned after INSERT");
            }

        } catch (SQLException e) {
            SqliteExceptionTranslator translator = new SqliteExceptionTranslator();
            throw translator.translate(e, "Creating user");
        }
    }

    private User mapUser(ResultSet resultSet) throws SQLException {
        long userId = resultSet.getLong("id");
        String username = resultSet.getString("username");
        String password = resultSet.getString("password");
        String createdAt = resultSet.getString("created_at");

        LocalDateTime dateTime;

        try {
            dateTime = LocalDateTime.parse(createdAt.replace(" ", "T"));
        } catch (DateTimeParseException e) {
            throw new MappingException("Failed to parse user creation date", e);
        }
        User user = new User(userId, username, password, dateTime);
        return user;
    }
}