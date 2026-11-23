// OWNER: CLI developer (Transport)
// GITLAB ISSUE(S): Add CLI input validation and tests
// STATUS: TODO SKELETON - NOT IMPLEMENTED. Implement in a feature branch and add tests.

package dev.rentaltracker.transport;

import dev.rentaltracker.repository.exception.RepositoryException;

public final class UserFacingErrorPresenter {
    public void show(RepositoryException error) {
        // TODO: Friendly messages; return safely to main menu.
        // Avoid printing raw SQL statements or sensitive paths to users.
        throw new UnsupportedOperationException("TODO: Implement error presentation");
    }
}
