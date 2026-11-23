// OWNER: Team Lead (Domain / Service)
// GITLAB ISSUE(S): Implement account and inventory services
// STATUS: TODO SKELETON - NOT IMPLEMENTED. Implement in a feature branch and add tests.

package dev.rentaltracker.service;

import dev.rentaltracker.domain.User;

public final class AccountService {
    public User loadOrCreateOwner(String usernameOnFirstLaunch) {
        // TODO: First launch creates owner; later runs load the SAME owner.
        // Coordinate how the owner is distinguished from renters in the users table.
        throw new UnsupportedOperationException("TODO: Implement account service");
    }
}
