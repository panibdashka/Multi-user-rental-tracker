// OWNER: Database developer (SQLite / Repository)
// GITLAB ISSUE(S): Implement database connection and exception handling

package dev.rentaltracker.repository.exception;

public final class ConstraintViolationException extends RepositoryException {
    public enum ConstraintType { NOT_NULL, UNIQUE, CHECK, FOREIGN_KEY }
    private final ConstraintType type;

    public ConstraintViolationException(ConstraintType type, String message, Throwable cause) {
        super(message, cause);
        this.type = type;
    }

    public ConstraintType getType() { return type; }

    @Override public Kind kind() { return Kind.CONSTRAINT; }
    @Override public String code() { return type.name(); }
}
