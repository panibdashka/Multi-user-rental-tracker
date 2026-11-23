// OWNER: Database developer (SQLite / Repository)
// GITLAB ISSUE(S): Implement database connection and exception handling
// STATUS: TODO SKELETON - NOT IMPLEMENTED. Implement in a feature branch and add tests.

package dev.rentaltracker.repository.exception;

public final class DatabaseOpenException extends RepositoryException {
    public DatabaseOpenException(String message, Throwable cause) { super(message, cause); }
}
