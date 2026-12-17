package dev.rentaltracker.domain;

/** Shared error categories. The UI never receives SQL or file paths as display text. */
public abstract class OperationFailure extends RuntimeException {
    public enum Kind { NOT_FOUND, INVALID_DATA, CONSTRAINT, UNAVAILABLE }

    protected OperationFailure(String message, Throwable cause) {
        super(message, cause);
    }

    public Kind kind() { return Kind.UNAVAILABLE; }
    public String code() { return kind().name(); }
}
