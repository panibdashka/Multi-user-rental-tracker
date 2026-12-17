// OWNER: Database developer (SQLite / Repository)
// GITLAB ISSUE(S): Implement database connection and exception handling

package dev.rentaltracker.repository.exception;

public final class MappingException extends RepositoryException {
    public MappingException(String message, Throwable cause) { super(message, cause); }

    @Override public Kind kind() { return Kind.INVALID_DATA; }
}
