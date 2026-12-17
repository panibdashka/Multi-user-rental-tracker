package dev.rentaltracker.transport;

import dev.rentaltracker.domain.OperationFailure;
import java.io.PrintStream;

public record UserFacingErrorPresenter(PrintStream out) {
    public void show(OperationFailure error) {
        String message = switch (error.kind()) {
            case NOT_FOUND -> "Record not found. Refresh the list.";
            case CONSTRAINT -> "Database constraint: " + error.code();
            case INVALID_DATA -> "Stored data is invalid. Check the database.";
            case UNAVAILABLE -> "Database unavailable. Check the file and try again.";
        };
        out.println(message);
    }
}
