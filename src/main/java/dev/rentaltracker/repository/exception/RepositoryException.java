// OWNER: Database developer (SQLite / Repository)
// GITLAB ISSUE(S): Implement database connection and exception handling

package dev.rentaltracker.repository.exception;

public class RepositoryException extends dev.rentaltracker.domain.OperationFailure {
    public RepositoryException(String message, Throwable cause) { super(message, cause); }
    public RepositoryException(String message) { super(message, null); }
}