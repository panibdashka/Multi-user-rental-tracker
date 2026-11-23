// OWNER: Database developer (SQLite / Repository)
// GITLAB ISSUE(S): Implement database connection and exception handling
// STATUS: TODO SKELETON - NOT IMPLEMENTED. Implement in a feature branch and add tests.

package dev.rentaltracker.repository.exception;

public class RepositoryException extends RuntimeException {
    public RepositoryException(String message, Throwable cause) { super(message, cause); }
    public RepositoryException(String message) { super(message); }
}
