package dev.rentaltracker.transport;

import dev.rentaltracker.repository.exception.*;
import java.io.PrintStream;

public record UserFacingErrorPresenter(PrintStream out) {
    public void show(RepositoryException error) {
        if (error instanceof RecordNotFoundException) out.println("Record not found. Refresh the list.");
        else if (error instanceof ConstraintViolationException violation)
            out.println("Database constraint: " + violation.getType());
        else if (error instanceof MappingException) out.println("Stored data is invalid. Check the database.");
        else out.println("Database unavailable. Check the file and try again.");
    }
}
