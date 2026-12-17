// OWNER: Database developer (SQLite / Repository)
// GITLAB ISSUE(S): Implement User and Item repositories; Initialize project structure and define layer contracts (existing GitLab Issue #2)

package dev.rentaltracker.repository;

import dev.rentaltracker.domain.User;
import java.util.Optional;

public interface UserRepository {
    Optional<User> findById(long id);
    Optional<User> findByUsername(String username);
    Optional<User> findPrimaryOwner();
    User create(String username);
}