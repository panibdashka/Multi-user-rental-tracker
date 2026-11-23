// OWNER: Database developer (SQLite / Repository)
// GITLAB ISSUE(S): Implement database connection and exception handling
// STATUS: TODO SKELETON - NOT IMPLEMENTED. Implement in a feature branch and add tests.

package dev.rentaltracker.repository.exception;

public final class ConstraintViolationException extends RepositoryException {
    public enum ConstraintType { NOT_NULL, UNIQUE, CHECK, FOREIGN_KEY }
    private final ConstraintType type;

    public ConstraintViolationException(ConstraintType type, String message, Throwable cause) {
        super(message, cause);
        this.type = type;
    }

    public ConstraintType getType() { return type; }
}
