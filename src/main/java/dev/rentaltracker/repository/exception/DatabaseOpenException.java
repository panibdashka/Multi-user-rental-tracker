// OWNER: Database developer (SQLite / Repository)
// GITLAB ISSUE(S): Implement database connection and exception handling

package dev.rentaltracker.repository.exception;

public final class DatabaseOpenException extends RepositoryException {
    public DatabaseOpenException(String message, Throwable cause) { super(message, cause); }
}