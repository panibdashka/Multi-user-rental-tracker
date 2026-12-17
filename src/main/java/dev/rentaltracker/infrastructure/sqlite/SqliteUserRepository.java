// OWNER: Database developer (SQLite / Repository)
// GITLAB ISSUE(S): Implement User and Item repositories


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

        String sql = "SELECT * FROM users WHERE id = ?";

        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setLong(1, id);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {

                return resultSet.next() ? Optional.of(mapUser(resultSet)) : Optional.empty();
            }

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

                return resultSet.next() ? Optional.of(mapUser(resultSet)) : Optional.empty();
            }

        } catch (SQLException e) {
            SqliteExceptionTranslator translator = new SqliteExceptionTranslator();
            throw translator.translate(e, "Finding user by username");
        }
    }

    @Override
    public Optional<User> findPrimaryOwner() {

        return findById(1);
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
            return new User(userId, username, password, dateTime);
        } catch (DateTimeParseException | IllegalArgumentException e) {
            throw new MappingException("Invalid user record", e);
        }

    }
}