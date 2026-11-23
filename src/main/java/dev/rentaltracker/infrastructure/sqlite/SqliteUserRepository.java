// OWNER: Database developer (SQLite / Repository)
// GITLAB ISSUE(S): Implement User and Item repositories
// STATUS: TODO SKELETON - NOT IMPLEMENTED. Implement in a feature branch and add tests.

package dev.rentaltracker.infrastructure.sqlite;

import dev.rentaltracker.domain.User;
import dev.rentaltracker.repository.UserRepository;
import java.util.Optional;

public final class SqliteUserRepository implements UserRepository {
    @Override public Optional<User> findById(long id) {
        // TODO: PreparedStatement + correct mapping / typed error handling.
        throw new UnsupportedOperationException("TODO: findById");
    }
    @Override public Optional<User> findByUsername(String username) {
        throw new UnsupportedOperationException("TODO: findByUsername");
    }
    @Override public Optional<User> findPrimaryOwner() {
        // TODO: Agree first-run owner identity with Team Lead.
        throw new UnsupportedOperationException("TODO: findPrimaryOwner");
    }
    @Override public User create(String username) {
        throw new UnsupportedOperationException("TODO: create user");
    }
}
