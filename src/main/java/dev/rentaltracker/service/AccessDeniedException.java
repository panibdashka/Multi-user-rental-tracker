package dev.rentaltracker.service;

/** A refused login or an action on someone else's item. The message is safe to show. */
public final class AccessDeniedException extends RuntimeException {
    private final String reason;
    private final Object[] logFields;

    /** @param logFields key/value pairs for the log entry, never shown to the user */
    public AccessDeniedException(String reason, String userMessage, Object... logFields) {
        super(userMessage);
        this.reason = reason;
        this.logFields = logFields;
    }

    public String reason() { return reason; }
    public Object[] logFields() { return logFields.clone(); }
}
