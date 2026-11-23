// OWNER: Team Lead (Domain / Service)
// GITLAB ISSUE(S): Implement domain models and item state machine
// STATUS: TODO SKELETON - NOT IMPLEMENTED. Implement in a feature branch and add tests.

package dev.rentaltracker.domain;

/** Keep stored SQLite status values aligned with these states. */
public enum ItemStatus {
    AVAILABLE, RENTED, UNLISTED
}
