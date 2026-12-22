package dev.rentaltracker.infrastructure;

import dev.rentaltracker.DatabaseTest;
import dev.rentaltracker.repository.exception.ConstraintViolationException;
import static dev.rentaltracker.repository.exception.ConstraintViolationException.ConstraintType.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class DatabaseConstraintTest extends DatabaseTest {
    @Test void usernameUnique() {
        user("owner");
        assertEquals(UNIQUE, assertThrows(ConstraintViolationException.class, () -> user("owner")).getType());
    }

    @Test void passwordRequired() {
        assertEquals(NOT_NULL, assertThrows(ConstraintViolationException.class,
                () -> users.create("owner", null)).getType());
    }

    @Test void rentalNeedsAnItem() {
        var now = LocalDateTime.now();
        user("owner");
        assertEquals(FOREIGN_KEY, assertThrows(ConstraintViolationException.class,
                () -> rentals.create(99, 1, now, now.plusDays(1))).getType());
    }

    @Test void nameRequired() {
        user("owner");
        assertEquals(NOT_NULL, assertThrows(ConstraintViolationException.class,
                () -> items.create(1, null, null, BigDecimal.ONE)).getType());
    }

    @Test void statusesChecked() throws Exception {
        user("owner");
        items.create(1, "Tent", null, BigDecimal.ONE);
        try (var s = db.createStatement()) {
            for (String sql : new String[]{"UPDATE listed_items SET status='sold'",
                    "INSERT INTO rentals(item_id,renter_id,end_time,status) VALUES(1,1,'2099-01-01','lost')"}) {
                var error = assertThrows(java.sql.SQLException.class, () -> s.executeUpdate(sql));
                var typed = new SqliteExceptionTranslator().translate(error, "status");
                assertEquals(CHECK, assertInstanceOf(ConstraintViolationException.class, typed).getType());
            }
        }
    }

    @Test void invalidStoredStatusPropagatesThroughRepository() throws Exception {
        user("owner");
        items.create(1, "Tent", null, BigDecimal.ONE);
        // The public API only accepts valid enum values. Simulate a bad database-side write.
        try (var s = db.createStatement()) {
            s.execute("CREATE TRIGGER invalid_status AFTER UPDATE OF status ON listed_items "
                    + "BEGIN UPDATE listed_items SET status='sold' WHERE item_id=NEW.item_id; END");
        }
        var error = assertThrows(ConstraintViolationException.class,
                () -> items.updateStatus(1, dev.rentaltracker.domain.ItemStatus.UNLISTED));
        assertEquals(CHECK, error.getType());
        assertEquals("available", scalar("SELECT status FROM listed_items WHERE item_id=1"));
    }
}
