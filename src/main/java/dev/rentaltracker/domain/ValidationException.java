package dev.rentaltracker.domain;

/** Rejected input. The message is safe to show; entity, field and reason go to the log. */
public final class ValidationException extends IllegalArgumentException {
    private final String entity;
    private final String field;
    private final String reason;

    public ValidationException(String entity, String field, String reason, String userMessage) {
        super(userMessage);
        this.entity = entity;
        this.field = field;
        this.reason = reason;
    }

    public String entity() { return entity; }
    public String field() { return field; }
    public String reason() { return reason; }

    static String required(String entity, String field, String value) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(entity, field, "blank", field.replace('_', ' ') + " is required");
        }
        return value.strip();
    }
}
