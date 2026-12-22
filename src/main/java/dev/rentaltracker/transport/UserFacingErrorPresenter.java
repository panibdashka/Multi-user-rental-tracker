package dev.rentaltracker.transport;

import dev.rentaltracker.domain.OperationFailure;
import dev.rentaltracker.domain.ValidationException;
import dev.rentaltracker.logging.StructuredLogger;
import dev.rentaltracker.service.AccessDeniedException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Decides what the user sees and what goes to the log. The user gets one short sentence;
 * the log gets the operation, the reason and the technical detail. SQL never reaches the screen.
 */
public record UserFacingErrorPresenter(PrintStream out, StructuredLogger log) {
    /** Runs one operation; a recoverable failure is shown and logged, and the caller carries on. */
    public <T> Optional<T> attempt(String op, Supplier<T> action) {
        try {
            return Optional.ofNullable(action.get());
        } catch (NoSuchElementException | UncheckedIOException inputClosed) {
            throw inputClosed; // nobody left to answer: let the app shut down
        } catch (RuntimeException e) {
            show(op, e);
            return Optional.empty();
        }
    }

    public void show(String op, RuntimeException error) {
        out.println(message(op, error));
    }

    private String message(String op, RuntimeException error) {
        if (error instanceof ValidationException invalid) {
            log.warn("validation.failed", "op", op, "entity", invalid.entity(), "field", invalid.field(),
                    "reason", invalid.reason());
            return capitalize(invalid.getMessage()) + ".";
        }
        if (error instanceof AccessDeniedException denied) {
            Object[] fields = concat(new Object[]{"op", op, "reason", denied.reason()}, denied.logFields());
            log.warn("access.denied", fields);
            return capitalize(denied.getMessage()) + ".";
        }
        if (error instanceof IllegalStateException) { // item state rules, e.g. relisting a rented item
            log.warn("rule.rejected", "op", op, "reason", error.getMessage());
            return error.getMessage() + ".";
        }
        if (error instanceof OperationFailure failure) {
            log.error("db.query", "op", op, "error", errorName(failure.kind()), "code", failure.code(),
                    "detail", failure.getMessage(), "cause", cause(failure));
            return switch (failure.kind()) {
                case NOT_FOUND -> "That record no longer exists. Refresh the list.";
                case CONSTRAINT -> "That change conflicts with the stored data and was not saved.";
                case INVALID_DATA -> "Some stored data is damaged and can't be shown.";
                case UNAVAILABLE -> "The database is unavailable right now. Try again.";
            };
        }
        log.error("unexpected", "op", op, "exception", error.getClass().getName(), "detail", error.getMessage());
        return "Something went wrong. Nothing was changed.";
    }

    private static String errorName(OperationFailure.Kind kind) {
        return switch (kind) {
            case NOT_FOUND -> "not_found";
            case CONSTRAINT -> "constraint_violation";
            case INVALID_DATA -> "malformed_row";
            case UNAVAILABLE -> "database_error";
        };
    }

    private static String cause(Throwable error) {
        return error.getCause() == null ? "none" : error.getCause().getClass().getSimpleName()
                + ":" + error.getCause().getMessage();
    }

    private static String capitalize(String text) {
        return Character.toUpperCase(text.charAt(0)) + text.substring(1); // messages are never empty
    }

    private static Object[] concat(Object[] first, Object[] second) {
        Object[] all = java.util.Arrays.copyOf(first, first.length + second.length);
        System.arraycopy(second, 0, all, first.length, second.length);
        return all;
    }
}
