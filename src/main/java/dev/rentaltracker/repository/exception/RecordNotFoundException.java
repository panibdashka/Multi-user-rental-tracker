// OWNER: Database developer (SQLite / Repository)
// GITLAB ISSUE(S): Implement database connection and exception handling

package dev.rentaltracker.repository.exception;

public final class RecordNotFoundException extends RepositoryException {
    public RecordNotFoundException(String message) { super(message); }

    @Override public Kind kind() { return Kind.NOT_FOUND; }
}
