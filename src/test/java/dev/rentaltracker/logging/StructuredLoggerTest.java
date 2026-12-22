package dev.rentaltracker.logging;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StructuredLoggerTest {
    private final StringWriter text = new StringWriter();
    private final StructuredLogger log = new StructuredLogger(new PrintWriter(text),
            Clock.fixed(Instant.parse("2026-03-15T02:14:08.123Z"), ZoneOffset.UTC));

    @Test void writesTheSharedFormat() {
        log.info("rental.created", "rental_id", 42, "item_id", 7, "renter_id", 3);
        log.warn("validation.failed", "entity", "Item", "field", "cost", "reason", "negative");
        log.error("db.query", "op", "rental.create", "error", "constraint_violation");
        assertEquals("""
                2026-03-15T02:14:08Z | INFO  | rental.created    | rental_id=42 item_id=7 renter_id=3
                2026-03-15T02:14:08Z | WARN  | validation.failed | entity=Item field=cost reason=negative
                2026-03-15T02:14:08Z | ERROR | db.query          | op=rental.create error=constraint_violation
                """, text.toString().replace(System.lineSeparator(), "\n"));
    }

    @Test void userTextCannotForgeEntriesOrFields() {
        log.warn("x", "detail", "a\n2026 | INFO | fake | k=v");
        assertEquals(1, text.toString().lines().count());
        assertTrue(text.toString().contains("detail=a_2026___INFO___fake___k_v"));
    }

    @Test void rejectsUnpairedFields() {
        assertThrows(IllegalArgumentException.class, () -> log.info("x", "key"));
    }
}
