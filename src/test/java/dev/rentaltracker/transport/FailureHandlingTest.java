package dev.rentaltracker.transport;

import dev.rentaltracker.domain.ValidationException;
import dev.rentaltracker.logging.StructuredLogger;
import dev.rentaltracker.repository.exception.*;
import dev.rentaltracker.service.AccessDeniedException;
import dev.rentaltracker.RentalTrackerApplication;
import java.io.*;
import java.nio.file.*;
import java.time.Clock;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class FailureHandlingTest {
    private final ByteArrayOutputStream screen = new ByteArrayOutputStream();
    private final StringWriter logText = new StringWriter();
    private final UserFacingErrorPresenter presenter = new UserFacingErrorPresenter(new PrintStream(screen),
            new StructuredLogger(new PrintWriter(logText), Clock.systemUTC()));

    private String lastLogLine() {
        var lines = logText.toString().lines().toList();
        return lines.get(lines.size() - 1);
    }

    @Test void hidesTechnicalDetailsButLogsThem() {
        presenter.show("item.list", new MappingException("private path", null));
        assertTrue(lastLogLine().contains("| ERROR | db.query          | op=item.list error=malformed_row"));
        presenter.show("rental.create", new ConstraintViolationException(ConstraintViolationException.ConstraintType.CHECK,
                "private SQL", new java.sql.SQLException("SQLITE_CONSTRAINT_CHECK")));
        assertTrue(lastLogLine().contains("op=rental.create error=constraint_violation code=CHECK detail=private_SQL"));
        assertTrue(lastLogLine().contains("SQLITE_CONSTRAINT_CHECK"));
        presenter.show("rental.return", new RecordNotFoundException("private record"));
        assertTrue(lastLogLine().contains("error=not_found"));
        presenter.show("x", new RepositoryException("private db"));
        assertTrue(lastLogLine().contains("error=database_error"));
        String shown = screen.toString();
        assertFalse(shown.contains("private"));
        assertFalse(shown.contains("SQLITE"));
        assertTrue(shown.contains("no longer exists"));
        assertTrue(shown.contains("damaged"));
        assertTrue(shown.contains("conflicts"));
        assertTrue(shown.contains("unavailable"));
    }

    @Test void validationFailureIsAWarningWithEntityFieldAndReason() {
        presenter.show("item.list", new ValidationException("Item", "cost", "negative", "cost per day can't be negative"));
        assertEquals("Cost per day can't be negative.\n", screen.toString().replace("\r\n", "\n"));
        assertTrue(lastLogLine().matches(".*Z \\| WARN  \\| validation.failed \\| op=item.list entity=Item field=cost reason=negative"),
                lastLogLine());
    }

    @Test void accessDeniedLogsReasonAndContext() {
        presenter.show("inventory.view", new AccessDeniedException("not_owner", "you can only change items you own",
                "user_id", 2, "item_id", 7));
        assertTrue(screen.toString().contains("You can only change items you own."));
        assertTrue(lastLogLine().contains("| WARN  | access.denied     | op=inventory.view reason=not_owner user_id=2 item_id=7"));
    }

    @Test void ruleAndUnexpectedFailures() {
        presenter.show("inventory.view", new IllegalStateException("Cannot relist an item that is still out on rental"));
        assertTrue(lastLogLine().contains("| WARN  | rule.rejected"));
        presenter.show("item.list", new NullPointerException("internal"));
        assertTrue(lastLogLine().contains("| ERROR | unexpected        | op=item.list exception=java.lang.NullPointerException"));
        assertTrue(screen.toString().contains("Something went wrong. Nothing was changed."));
        assertFalse(screen.toString().contains("internal"));
    }

    @Test void attemptReturnsResultOrEmpty() {
        assertEquals("ok", presenter.attempt("x", () -> "ok").orElseThrow());
        assertTrue(presenter.attempt("x", () -> { throw new IllegalStateException("No"); }).isEmpty());
        assertThrows(UncheckedIOException.class,
                () -> presenter.attempt("x", () -> { throw new UncheckedIOException(new IOException()); }));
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
