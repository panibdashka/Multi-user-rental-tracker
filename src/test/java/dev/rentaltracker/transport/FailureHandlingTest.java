package dev.rentaltracker.transport;

import dev.rentaltracker.repository.exception.*;
import dev.rentaltracker.RentalTrackerApplication;
import java.io.*;
import java.nio.file.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class FailureHandlingTest {
    @Test void hidesTechnicalDetails() {
        var buffer = new ByteArrayOutputStream();
        var presenter = new UserFacingErrorPresenter(new PrintStream(buffer));
        presenter.show(new MappingException("private path", null));
        presenter.show(new ConstraintViolationException(ConstraintViolationException.ConstraintType.CHECK, "private SQL", null));
        presenter.show(new RecordNotFoundException("private record"));
        assertFalse(buffer.toString().contains("private"));
        assertTrue(buffer.toString().contains("CHECK"));
        assertTrue(buffer.toString().contains("Record not found"));
        assertTrue(buffer.toString().contains("Stored data"));
    }

    @Test void handlesBrokenStreamsAndInvalidParent(@TempDir Path dir) throws Exception {
        var reader = new BufferedReader(new StringReader("test"));
        reader.close();
        var buffer = new ByteArrayOutputStream();
        RentalTrackerApplication.run(dir.resolve("a.db"), reader, new PrintStream(buffer));
        assertTrue(buffer.toString().contains("Input closed"));
        RentalTrackerApplication.run(dir.resolve("a.db/child"), reader, new PrintStream(buffer));
        assertTrue(buffer.toString().contains("Cannot access database file"));
    }
}
